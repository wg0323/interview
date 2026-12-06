package com.javainterview.paper.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.javainterview.category.constant.CategoryStatus;
import com.javainterview.category.entity.Category;
import com.javainterview.category.service.CategoryService;
import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.framework.ratelimit.RateLimiter;
import com.javainterview.paper.converter.PaperConverter;
import com.javainterview.paper.dto.PaperCreateDTO;
import com.javainterview.paper.entity.Paper;
import com.javainterview.paper.entity.PaperItem;
import com.javainterview.paper.mapper.PaperMapper;
import com.javainterview.paper.service.PaperItemService;
import com.javainterview.paper.service.PaperService;
import com.javainterview.paper.utils.PaperAllocator;
import com.javainterview.paper.vo.PaperVO;
import com.javainterview.question.constant.QuestionStatus;
import com.javainterview.question.entity.Question;
import com.javainterview.question.service.QuestionService;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 题单业务实现：分类校验、限频、随机抽题、快照落库。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaperServiceImpl extends ServiceImpl<PaperMapper, Paper> implements PaperService {

    private static final Set<Integer> ALLOWED_COUNTS = Set.of(5, 10, 20);
    private static final int MAX_CATEGORY_COUNT = 20;
    private static final int MAX_GENERATE_PER_HOUR = 10;
    private static final String CATEGORY_SEPARATOR = ",";

    private final PaperItemService paperItemService;
    private final CategoryService categoryService;
    private final QuestionService questionService;
    private final RateLimiter rateLimiter;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PaperVO generate(PaperCreateDTO dto, Long userId) {
        List<Long> categoryIds = resolveCategoryIds(dto);
        if (!rateLimiter.tryAcquire("paper:generate", userId.toString(), MAX_GENERATE_PER_HOUR,
                Duration.ofHours(1))) {
            throw new BizException(ErrorCode.TOO_MANY_REQUESTS.getCode(),
                    "生成题单过于频繁，请稍后再试");
        }
        Map<Long, Category> categories = requireOnlineCategories(categoryIds);

        List<Question> questions = questionService.listPublishedForPaper(categoryIds);
        Map<Long, List<Question>> grouped = questions.stream()
                .collect(Collectors.groupingBy(Question::getCategoryId));
        PaperAllocator.PaperAllocation allocation = PaperAllocator.allocate(
                grouped, categoryIds, dto.getCount(), ThreadLocalRandom.current());
        if (allocation.questions().isEmpty()) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "所选分类暂无可用题目");
        }

        Paper paper = new Paper();
        paper.setCategoryIds(categoryIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(CATEGORY_SEPARATOR)));
        paper.setItemCount(allocation.questions().size());
        paper.setCreatorUserId(userId);
        paper.setCreateTime(LocalDateTime.now());
        save(paper);
        List<PaperItem> items = buildItems(paper.getId(), allocation.questions(), categories);
        paperItemService.saveBatch(items);
        log.info("生成题单: paperId={}, userId={}, itemCount={}, fullCoverage={}, shortage={}",
                paper.getId(), userId, items.size(), allocation.fullCategoryCoverage(),
                allocation.shortage());
        return PaperConverter.toVO(paper, items, categoryIds, allocation.fullCategoryCoverage(),
                allocation.shortage(), Set.of());
    }

    @Override
    public PaperVO getDetail(Long id) {
        Paper paper = getById(id);
        if (paper == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "题单不存在");
        }
        List<PaperItem> items = paperItemService.listByPaper(id);
        Set<Long> questionIds = items.stream()
                .map(PaperItem::getQuestionId)
                .collect(Collectors.toSet());
        Map<Long, Integer> statusMap = questionIds.isEmpty()
                ? Map.of()
                : questionService.listByIds(questionIds).stream()
                        .collect(Collectors.toMap(Question::getId, Question::getStatus));
        Set<Long> offlineIds = questionIds.stream()
                .filter(questionId -> !Integer.valueOf(QuestionStatus.PUBLISHED)
                        .equals(statusMap.get(questionId)))
                .collect(Collectors.toSet());
        return PaperConverter.toVO(paper, items, parseCategoryIds(paper.getCategoryIds()),
                null, null, offlineIds);
    }

    private List<Long> resolveCategoryIds(PaperCreateDTO dto) {
        if (dto.getCount() == null || !ALLOWED_COUNTS.contains(dto.getCount())) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "题目数量仅支持 5、10、20");
        }
        List<Long> categoryIds = dto.getCategoryIds() == null
                ? List.of()
                : dto.getCategoryIds().stream()
                        .filter(Objects::nonNull)
                        .distinct()
                        .toList();
        if (categoryIds.isEmpty()) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "请至少选择一个分类");
        }
        if (categoryIds.size() > MAX_CATEGORY_COUNT) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(),
                    "分类最多选择 " + MAX_CATEGORY_COUNT + " 个");
        }
        return categoryIds;
    }

    private Map<Long, Category> requireOnlineCategories(List<Long> categoryIds) {
        Map<Long, Category> categories = categoryService.listByIds(categoryIds).stream()
                .collect(Collectors.toMap(Category::getId, category -> category));
        boolean unavailable = categories.size() != categoryIds.size()
                || categories.values().stream()
                        .anyMatch(category -> !Integer.valueOf(CategoryStatus.ONLINE)
                                .equals(category.getStatus()));
        if (unavailable) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "分类不存在或已下线");
        }
        return categories;
    }

    private List<PaperItem> buildItems(Long paperId, List<Question> questions,
                                       Map<Long, Category> categories) {
        List<PaperItem> items = new ArrayList<>(questions.size());
        int sort = 1;
        for (Question question : questions) {
            PaperItem item = new PaperItem();
            item.setPaperId(paperId);
            item.setQuestionId(question.getId());
            item.setTitleSnapshot(question.getTitle());
            Category category = categories.get(question.getCategoryId());
            item.setCategoryNameSnapshot(category == null ? "" : category.getName());
            item.setDifficultySnapshot(question.getDifficulty());
            item.setSort(sort++);
            items.add(item);
        }
        return items;
    }

    private List<Long> parseCategoryIds(String categoryIds) {
        if (!StringUtils.hasText(categoryIds)) {
            return List.of();
        }
        return Arrays.stream(categoryIds.split(CATEGORY_SEPARATOR))
                .filter(StringUtils::hasText)
                .map(Long::valueOf)
                .toList();
    }
}
