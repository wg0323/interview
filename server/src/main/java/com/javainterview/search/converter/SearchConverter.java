package com.javainterview.search.converter;

import com.javainterview.search.dto.SearchHit;
import com.javainterview.search.util.HighlightSanitizer;
import com.javainterview.search.vo.SearchExperienceItemVO;
import com.javainterview.search.vo.SearchQuestionItemVO;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * ES 命中结果转 C 端搜索 VO。
 */
public final class SearchConverter {

    private static final int SNIPPET_LENGTH = 120;

    private SearchConverter() {
    }

    public static SearchQuestionItemVO toQuestionVO(SearchHit hit, String categoryName) {
        Map<String, Object> source = hit.source();
        SearchQuestionItemVO vo = new SearchQuestionItemVO();
        vo.setId(longValue(source.get("id")));
        vo.setTitle(stringValue(source.get("title")));
        vo.setHighlightTitle(highlightOr(hit, "title", vo.getTitle()));
        vo.setSnippet(snippet(hit, "answerText"));
        vo.setCategoryId(longValue(source.get("categoryId")));
        vo.setCategoryName(categoryName);
        vo.setTags(stringList(source.get("tags")));
        vo.setDifficulty(intValue(source.get("difficulty")));
        vo.setType(intValue(source.get("type")));
        return vo;
    }

    public static SearchExperienceItemVO toExperienceVO(SearchHit hit) {
        Map<String, Object> source = hit.source();
        SearchExperienceItemVO vo = new SearchExperienceItemVO();
        vo.setId(longValue(source.get("id")));
        vo.setTitle(stringValue(source.get("title")));
        vo.setHighlightTitle(highlightOr(hit, "title", vo.getTitle()));
        vo.setSnippet(snippet(hit, "content"));
        vo.setCompany(stringValue(source.get("company")));
        vo.setRole(stringValue(source.get("role")));
        vo.setInterviewDate(stringValue(source.get("interviewDate")));
        vo.setRound(stringValue(source.get("round")));
        vo.setResult(stringValue(source.get("result")));
        vo.setLikeCount(intValue(source.get("likeCount")));
        vo.setCommentCount(intValue(source.get("commentCount")));
        return vo;
    }

    private static String highlightOr(SearchHit hit, String field, String fallback) {
        List<String> fragments = hit.highlight().get(field);
        if (fragments != null && !fragments.isEmpty()) {
            return HighlightSanitizer.sanitize(fragments.get(0));
        }
        return HighlightSanitizer.plain(fallback);
    }

    private static String snippet(SearchHit hit, String field) {
        List<String> fragments = hit.highlight().get(field);
        if (fragments != null && !fragments.isEmpty()) {
            return HighlightSanitizer.sanitize(fragments.get(0));
        }
        return HighlightSanitizer.plain(
                HighlightSanitizer.firstChars(stringValue(hit.source().get(field)), SNIPPET_LENGTH));
    }

    private static List<String> stringList(Object value) {
        if (!(value instanceof List<?> list)) {
            return List.of();
        }
        List<String> result = new ArrayList<>(list.size());
        for (Object item : list) {
            result.add(stringValue(item));
        }
        return result;
    }

    private static String stringValue(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private static Long longValue(Object value) {
        if (value == null || String.valueOf(value).isEmpty()) {
            return null;
        }
        try {
            return Long.valueOf(String.valueOf(value));
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private static Integer intValue(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value == null || String.valueOf(value).isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(String.valueOf(value));
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}
