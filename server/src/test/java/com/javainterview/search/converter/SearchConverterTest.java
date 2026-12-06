package com.javainterview.search.converter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.javainterview.search.dto.SearchHit;
import com.javainterview.search.vo.SearchQuestionItemVO;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * ES 命中结果转搜索 VO。
 */
class SearchConverterTest {

    @Test
    void should_convert_question_hit_when_highlight_exists() {
        SearchHit hit = new SearchHit("2129394915893608450",
                Map.of("id", "2129394915893608450",
                        "categoryId", "1002",
                        "title", "HashMap 原理",
                        "tags", List.of("集合", "HashMap"),
                        "difficulty", 2,
                        "type", 1),
                Map.of("title", List.of("[[H]]HashMap[[/H]] 原理")));

        SearchQuestionItemVO vo = SearchConverter.toQuestionVO(hit, "集合");

        assertEquals(2129394915893608450L, vo.getId());
        assertEquals("集合", vo.getCategoryName());
        assertEquals("HashMap 原理", vo.getTitle());
        assertTrue(vo.getHighlightTitle().contains("<mark>HashMap</mark>"));
        assertEquals(2, vo.getDifficulty());
        assertEquals(List.of("集合", "HashMap"), vo.getTags());
    }

    @Test
    void should_escape_snippet_when_no_highlight() {
        SearchHit hit = new SearchHit("1",
                Map.of("id", "1", "title", "题", "answerText", "<script>alert(1)</script>"),
                Map.of());

        SearchQuestionItemVO vo = SearchConverter.toQuestionVO(hit, "分类");

        assertEquals("&lt;script&gt;alert(1)&lt;/script&gt;", vo.getSnippet());
    }
}
