package com.javainterview.search.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

/**
 * 搜索查询构造：发布态过滤、字段权重与高亮标记。
 */
class SearchQueryBuilderTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final SearchQueryBuilder builder = new SearchQueryBuilder(objectMapper);

    @Test
    void should_filter_published_and_highlight_when_building_question_query() throws Exception {
        JsonNode root = objectMapper.readTree(builder.buildQuestionQuery("线程池", 10, 20));

        assertEquals(10, root.path("from").asInt());
        assertEquals(20, root.path("size").asInt());
        assertEquals(1, root.path("query").path("bool").path("filter").get(0)
                .path("term").path("status").asInt());
        assertEquals("线程池", root.path("query").path("bool").path("must").get(0)
                .path("multi_match").path("query").asText());
        assertTrue(root.path("query").path("bool").path("must").get(0)
                .path("multi_match").path("fields").toString().contains("title^3"));
        assertEquals("[[H]]", root.path("highlight").path("pre_tags").get(0).asText());
        assertEquals(120, root.path("highlight").path("fields").path("answerText")
                .path("fragment_size").asInt());
    }

    @Test
    void should_use_experience_content_when_building_experience_query() throws Exception {
        JsonNode root = objectMapper.readTree(builder.buildExperienceQuery("项目", 0, 10));

        assertTrue(root.path("query").path("bool").path("must").get(0)
                .path("multi_match").path("fields").toString().contains("content"));
        assertEquals(1, root.path("query").path("bool").path("filter").get(0)
                .path("term").path("status").asInt());
    }
}
