package com.javainterview.search.service.impl;

import com.javainterview.category.entity.Category;
import com.javainterview.category.service.CategoryService;
import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.response.PageResult;
import com.javainterview.common.util.PageUtils;
import com.javainterview.search.constant.SearchIndexConstant;
import com.javainterview.search.converter.SearchConverter;
import com.javainterview.search.dto.SearchPage;
import com.javainterview.search.service.SearchIndexer;
import com.javainterview.search.service.SearchService;
import com.javainterview.search.vo.SearchExperienceItemVO;
import com.javainterview.search.vo.SearchQuestionItemVO;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 搜索业务：ES 查询、分类名补全与高亮结果转换。
 */
@Service
@RequiredArgsConstructor
public class SearchServiceImpl implements SearchService {

    private static final int KEYWORD_MAX_LENGTH = 50;

    private final SearchIndexer searchIndexer;
    private final SearchQueryBuilder searchQueryBuilder;
    private final CategoryService categoryService;

    @Override
    public PageResult<SearchQuestionItemVO> searchQuestions(String keyword, Integer pageNo,
                                                            Integer pageSize) {
        int resolvedPageNo = PageUtils.resolvePageNo(pageNo);
        int resolvedPageSize = PageUtils.resolvePageSize(pageSize);
        String normalizedKeyword = normalizeKeyword(keyword);
        int from = (resolvedPageNo - 1) * resolvedPageSize;

        searchIndexer.ensureIndices();
        SearchPage page = searchIndexer.search(
                SearchIndexConstant.QUESTION_ALIAS,
                searchQueryBuilder.buildQuestionQuery(normalizedKeyword, from, resolvedPageSize));

        List<SearchQuestionItemVO> records = page.hits().stream()
                .map(hit -> SearchConverter.toQuestionVO(hit, ""))
                .toList();
        Map<Long, String> categoryNames = categoryNames(records);
        records.forEach(record -> record.setCategoryName(
                categoryNames.getOrDefault(record.getCategoryId(), "")));

        return PageResult.of((int) page.total(), resolvedPageNo, resolvedPageSize, records);
    }

    @Override
    public PageResult<SearchExperienceItemVO> searchExperiences(String keyword, Integer pageNo,
                                                                Integer pageSize) {
        int resolvedPageNo = PageUtils.resolvePageNo(pageNo);
        int resolvedPageSize = PageUtils.resolvePageSize(pageSize);
        String normalizedKeyword = normalizeKeyword(keyword);
        int from = (resolvedPageNo - 1) * resolvedPageSize;

        searchIndexer.ensureIndices();
        SearchPage page = searchIndexer.search(
                SearchIndexConstant.EXPERIENCE_ALIAS,
                searchQueryBuilder.buildExperienceQuery(normalizedKeyword, from,
                        resolvedPageSize));

        List<SearchExperienceItemVO> records = page.hits().stream()
                .map(SearchConverter::toExperienceVO)
                .toList();
        return PageResult.of((int) page.total(), resolvedPageNo, resolvedPageSize, records);
    }

    private String normalizeKeyword(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "搜索关键词不能为空");
        }
        String normalized = keyword.trim();
        if (normalized.length() > KEYWORD_MAX_LENGTH) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(),
                    "搜索关键词最多 " + KEYWORD_MAX_LENGTH + " 个字符");
        }
        return normalized;
    }

    private Map<Long, String> categoryNames(List<SearchQuestionItemVO> records) {
        Set<Long> categoryIds = records.stream()
                .map(SearchQuestionItemVO::getCategoryId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (categoryIds.isEmpty()) {
            return Map.of();
        }
        return categoryService.listByIds(categoryIds).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));
    }
}
