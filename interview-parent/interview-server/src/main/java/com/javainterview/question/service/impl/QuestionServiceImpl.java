package com.javainterview.question.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.javainterview.audit.constant.AuditTargetType;
import com.javainterview.audit.service.AuditLogService;
import com.javainterview.category.entity.Category;
import com.javainterview.category.service.CategoryService;
import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.response.PageResult;
import com.javainterview.common.util.MarkdownUtils;
import com.javainterview.common.util.PageUtils;
import com.javainterview.question.constant.QuestionStatus;
import com.javainterview.question.converter.QuestionConverter;
import com.javainterview.question.dto.AdminQuestionQueryDTO;
import com.javainterview.question.dto.AppQuestionQueryDTO;
import com.javainterview.question.dto.QuestionSaveDTO;
import com.javainterview.question.entity.Question;
import com.javainterview.question.entity.QuestionAnswer;
import com.javainterview.question.entity.QuestionTag;
import com.javainterview.question.entity.Tag;
import com.javainterview.question.mapper.QuestionAnswerMapper;
import com.javainterview.question.mapper.QuestionMapper;
import com.javainterview.question.mapper.QuestionTagMapper;
import com.javainterview.question.service.QuestionService;
import com.javainterview.question.service.TagService;
import com.javainterview.question.vo.AdminQuestionDetailVO;
import com.javainterview.question.vo.AdminQuestionListItemVO;
import com.javainterview.question.vo.AppQuestionDetailVO;
import com.javainterview.question.vo.AppQuestionListItemVO;
import com.javainterview.question.vo.TagVO;
import com.javainterview.search.converter.QuestionDocumentConverter;
import com.javainterview.search.constant.SearchOutboxConstant;
import com.javainterview.search.dto.QuestionDocumentDTO;
import com.javainterview.search.service.SearchOutboxService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 题目业务实现：C 端只读、后台 CRUD、答案与标签同事务维护、写 search_outbox。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper, Question>
        implements QuestionService {

    private static final String SORT_DEFAULT = "default";
    private static final String SORT_LATEST = "latest";
    private static final int MAX_TAG_COUNT = 3;

    private final QuestionAnswerMapper questionAnswerMapper;
    private final QuestionTagMapper questionTagMapper;
    private final TagService tagService;
    private final CategoryService categoryService;
    private final SearchOutboxService searchOutboxService;
    private final AuditLogService auditLogService;
    private final ObjectMapper objectMapper;

    @Override
    public PageResult<AppQuestionListItemVO> pageApp(AppQuestionQueryDTO query) {
        int pageNo = PageUtils.resolvePageNo(query.getPageNo());
        int pageSize = PageUtils.resolvePageSize(query.getPageSize());
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Question::getStatus, QuestionStatus.PUBLISHED);
        if (query.getCategoryId() != null) {
            wrapper.eq(Question::getCategoryId, query.getCategoryId());
        }
        if (query.getTagId() != null) {
            List<Long> questionIds = questionIdsByTag(query.getTagId());
            if (questionIds.isEmpty()) {
                return PageResult.of(0, pageNo, pageSize, List.of());
            }
            wrapper.in(Question::getId, questionIds);
        }
        if (query.getDifficulty() != null) {
            checkRange(query.getDifficulty(), 1, 3, "难度取值为 1~3");
            wrapper.eq(Question::getDifficulty, query.getDifficulty());
        }
        if (query.getType() != null) {
            checkRange(query.getType(), 1, 3, "题型取值为 1~3");
            wrapper.eq(Question::getType, query.getType());
        }
        applyAppSort(wrapper, query.getSort());
        Page<Question> page = page(new Page<>(pageNo, pageSize), wrapper);
        return PageResult.of((int) page.getTotal(), pageNo, pageSize, toAppItems(page.getRecords()));
    }

    @Override
    public AppQuestionDetailVO getAppDetail(Long id) {
        Question question = id == null ? null : getById(id);
        if (question == null || question.getStatus() == null
                || question.getStatus() != QuestionStatus.PUBLISHED) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "题目不存在或已下架");
        }
        Category category = categoryService.getById(question.getCategoryId());
        QuestionAnswer answer = answerOf(id);
        return QuestionConverter.toAppDetail(question,
                category == null ? "" : category.getName(),
                tagsOf(id),
                answer == null ? "" : answer.getAnswerMd());
    }

    @Override
    public List<Question> listPublishedForPaper(Collection<Long> categoryIds) {
        return lambdaQuery()
                .select(Question::getId, Question::getCategoryId, Question::getTitle,
                        Question::getDifficulty)
                .eq(Question::getStatus, QuestionStatus.PUBLISHED)
                .in(Question::getCategoryId, categoryIds)
                .list();
    }

    @Override
    public PageResult<AdminQuestionListItemVO> pageAdmin(AdminQuestionQueryDTO query) {
        int pageNo = PageUtils.resolvePageNo(query.getPageNo());
        int pageSize = PageUtils.resolvePageSize(query.getPageSize());
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        if (query.getCategoryId() != null) {
            wrapper.eq(Question::getCategoryId, query.getCategoryId());
        }
        if (query.getStatus() != null) {
            checkRange(query.getStatus(), 0, 2, "状态取值为 0~2");
            wrapper.eq(Question::getStatus, query.getStatus());
        }
        if (query.getDifficulty() != null) {
            checkRange(query.getDifficulty(), 1, 3, "难度取值为 1~3");
            wrapper.eq(Question::getDifficulty, query.getDifficulty());
        }
        if (query.getType() != null) {
            checkRange(query.getType(), 1, 3, "题型取值为 1~3");
            wrapper.eq(Question::getType, query.getType());
        }
        if (query.getAnswerSourceType() != null) {
            checkRange(query.getAnswerSourceType(), 0, 2, "答案来源取值为 0~2");
            wrapper.eq(Question::getAnswerSourceType, query.getAnswerSourceType());
        }
        if (query.getReviewStatus() != null) {
            checkRange(query.getReviewStatus(), 0, 2, "校对状态取值为 0~2");
            wrapper.eq(Question::getReviewStatus, query.getReviewStatus());
        }
        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            if (keyword.contains("%") || keyword.contains("_")) {
                throw new BizException(ErrorCode.BAD_REQUEST.getCode(),
                        "关键字不能包含 % 或 _");
            }
            wrapper.likeRight(Question::getTitle, keyword);
        }
        wrapper.orderByDesc(Question::getUpdateTime).orderByDesc(Question::getId);
        Page<Question> page = page(new Page<>(pageNo, pageSize), wrapper);
        Map<Long, String> categoryNames = categoryNamesOf(page.getRecords());
        List<AdminQuestionListItemVO> records = page.getRecords().stream()
                .map(question -> QuestionConverter.toAdminListItem(question,
                        categoryNames.getOrDefault(question.getCategoryId(), "")))
                .toList();
        return PageResult.of((int) page.getTotal(), pageNo, pageSize, records);
    }

    @Override
    public AdminQuestionDetailVO getAdminDetail(Long id) {
        Question question = id == null ? null : getById(id);
        if (question == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "题目不存在");
        }
        Category category = categoryService.getById(question.getCategoryId());
        QuestionAnswer answer = answerOf(id);
        return QuestionConverter.toAdminDetail(question,
                category == null ? "" : category.getName(),
                tagsOf(id),
                answer == null ? "" : answer.getAnswerMd());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdminQuestionDetailVO create(QuestionSaveDTO dto) {
        Category category = categoryService.getRequired(dto.getCategoryId());
        List<Tag> tags = requireTags(dto.getTagIds());
        Question question = QuestionConverter.toEntity(dto);
        question.setSourceCompany(trimToEmpty(dto.getSourceCompany()));
        question.setSourceRole(trimToEmpty(dto.getSourceRole()));
        save(question);
        String answerText = saveAnswer(question.getId(), dto.getAnswerMd());
        replaceTags(question.getId(), tags);
        enqueueQuestion(question, tags, answerText);
        return toAdminDetail(question.getId(), category.getName(), tags, dto.getAnswerMd());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdminQuestionDetailVO update(Long id, QuestionSaveDTO dto) {
        if (id == null || getById(id) == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "题目不存在");
        }
        Category category = categoryService.getRequired(dto.getCategoryId());
        List<Tag> tags = requireTags(dto.getTagIds());
        Question question = QuestionConverter.toEntity(dto);
        question.setId(id);
        question.setSourceCompany(trimToEmpty(dto.getSourceCompany()));
        question.setSourceRole(trimToEmpty(dto.getSourceRole()));
        updateById(question);
        String answerText = saveAnswer(id, dto.getAnswerMd());
        replaceTags(id, tags);
        enqueueQuestion(question, tags, answerText);
        return toAdminDetail(id, category.getName(), tags, dto.getAnswerMd());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (id == null || getById(id) == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "题目不存在");
        }
        removeById(id);
        questionTagMapper.deleteByQuestionId(id);
        searchOutboxService.deleteByAggregate(SearchOutboxConstant.AGGREGATE_QUESTION, id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void review(Long id, Integer status, String note, Long adminId, String ip) {
        Question question = getById(id);
        if (question == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "题目不存在");
        }
        question.setReviewStatus(status);
        question.setReviewNote(note == null ? "" : note.trim());
        question.setReviewBy(adminId);
        question.setReviewTime(LocalDateTime.now());
        updateById(question);
        auditLogService.record(adminId, "question.review", AuditTargetType.QUESTION, id,
                reviewDetail(status, note), ip);
        log.info("题目校对: questionId={}, status={}, adminId={}", id, status, adminId);
    }

    private String reviewDetail(Integer status, String note) {
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("status", status);
        detail.put("note", note == null ? "" : note);
        try {
            return objectMapper.writeValueAsString(detail);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("校对审计序列化失败", exception);
        }
    }

    private AdminQuestionDetailVO toAdminDetail(Long id, String categoryName, List<Tag> tags,
                                                String answerMd) {
        Question question = getById(id);
        List<TagVO> tagVOs = tags.stream().map(QuestionConverter::toTagVO).toList();
        return QuestionConverter.toAdminDetail(question, categoryName, tagVOs, answerMd);
    }

    private List<AppQuestionListItemVO> toAppItems(List<Question> questions) {
        if (questions.isEmpty()) {
            return List.of();
        }
        Map<Long, String> categoryNames = categoryNamesOf(questions);
        Map<Long, List<TagVO>> tags = tagMapOf(questions);
        return questions.stream()
                .map(question -> QuestionConverter.toAppListItem(question,
                        categoryNames.getOrDefault(question.getCategoryId(), ""),
                        tags.getOrDefault(question.getId(), List.of())))
                .toList();
    }

    private Map<Long, String> categoryNamesOf(List<Question> questions) {
        if (questions.isEmpty()) {
            return Map.of();
        }
        Set<Long> categoryIds = questions.stream()
                .map(Question::getCategoryId)
                .collect(Collectors.toSet());
        return categoryService.listByIds(categoryIds).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));
    }

    private Map<Long, List<TagVO>> tagMapOf(List<Question> questions) {
        List<Long> questionIds = questions.stream().map(Question::getId).toList();
        List<QuestionTag> links = questionTagMapper.selectList(new LambdaQueryWrapper<QuestionTag>()
                .in(QuestionTag::getQuestionId, questionIds));
        if (links.isEmpty()) {
            return Map.of();
        }
        Set<Long> tagIds = links.stream().map(QuestionTag::getTagId).collect(Collectors.toSet());
        Map<Long, Tag> tags = tagService.listByIds(tagIds).stream()
                .collect(Collectors.toMap(Tag::getId, tag -> tag));
        Map<Long, List<TagVO>> result = new LinkedHashMap<>();
        for (QuestionTag link : links) {
            Tag tag = tags.get(link.getTagId());
            if (tag != null) {
                result.computeIfAbsent(link.getQuestionId(), key -> new ArrayList<>())
                        .add(QuestionConverter.toTagVO(tag));
            }
        }
        return result;
    }

    private List<TagVO> tagsOf(Long questionId) {
        List<QuestionTag> links = questionTagMapper.selectList(new LambdaQueryWrapper<QuestionTag>()
                .eq(QuestionTag::getQuestionId, questionId));
        if (links.isEmpty()) {
            return List.of();
        }
        Map<Long, Tag> tags = tagService.listByIds(
                        links.stream().map(QuestionTag::getTagId).toList())
                .stream()
                .collect(Collectors.toMap(Tag::getId, tag -> tag));
        return links.stream()
                .map(link -> tags.get(link.getTagId()))
                .filter(Objects::nonNull)
                .map(QuestionConverter::toTagVO)
                .toList();
    }

    private QuestionAnswer answerOf(Long questionId) {
        return questionAnswerMapper.selectOne(new LambdaQueryWrapper<QuestionAnswer>()
                .eq(QuestionAnswer::getQuestionId, questionId));
    }

    private String saveAnswer(Long questionId, String answerMd) {
        String answerText = MarkdownUtils.extractAnswerText(answerMd);
        QuestionAnswer existing = answerOf(questionId);
        if (existing == null) {
            questionAnswerMapper.insert(QuestionConverter.toAnswer(questionId, answerMd, answerText));
        } else {
            existing.setAnswerMd(answerMd);
            existing.setAnswerText(answerText);
            questionAnswerMapper.updateById(existing);
        }
        return answerText;
    }

    private List<Tag> requireTags(List<Long> tagIds) {
        List<Long> distinctIds = tagIds.stream().distinct().toList();
        if (distinctIds.size() > MAX_TAG_COUNT) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(),
                    "标签最多 " + MAX_TAG_COUNT + " 个");
        }
        List<Tag> tags = tagService.listByIds(distinctIds);
        if (tags.size() != distinctIds.size()) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "标签不存在");
        }
        return tags;
    }

    private void replaceTags(Long questionId, List<Tag> tags) {
        questionTagMapper.deleteByQuestionId(questionId);
        for (Tag tag : tags) {
            QuestionTag link = new QuestionTag();
            link.setQuestionId(questionId);
            link.setTagId(tag.getId());
            questionTagMapper.insert(link);
        }
    }

    private void enqueueQuestion(Question question, List<Tag> tags, String answerText) {
        QuestionDocumentDTO document = QuestionDocumentConverter.toDocument(question,
                tags.stream().map(Tag::getName).toList(), answerText);
        searchOutboxService.upsertQuestion(document);
    }

    private List<Long> questionIdsByTag(Long tagId) {
        return questionTagMapper.selectList(new LambdaQueryWrapper<QuestionTag>()
                        .eq(QuestionTag::getTagId, tagId))
                .stream()
                .map(QuestionTag::getQuestionId)
                .distinct()
                .toList();
    }

    private void applyAppSort(LambdaQueryWrapper<Question> wrapper, String sortValue) {
        String sort = StringUtils.hasText(sortValue) ? sortValue.trim() : SORT_DEFAULT;
        if (SORT_DEFAULT.equals(sort)) {
            wrapper.orderByAsc(Question::getId);
        } else if (SORT_LATEST.equals(sort)) {
            wrapper.orderByDesc(Question::getUpdateTime).orderByDesc(Question::getId);
        } else {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(),
                    "排序方式取值为 default 或 latest");
        }
    }

    private void checkRange(int value, int min, int max, String message) {
        if (value < min || value > max) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), message);
        }
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
