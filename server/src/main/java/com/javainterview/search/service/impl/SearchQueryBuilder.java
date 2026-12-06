package com.javainterview.search.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.javainterview.search.util.HighlightSanitizer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 构造 ES 查询 JSON，题目与面经共用过滤与高亮规则。
 */
@Component
@RequiredArgsConstructor
public class SearchQueryBuilder {

    private final ObjectMapper objectMapper;

    public String buildQuestionQuery(String keyword, int from, int size) {
        ObjectNode root = baseQuery(keyword, from, size);
        ObjectNode bool = root.path("query").path("bool").deepCopy();
        ArrayNode must = bool.withArray("must");
        ObjectNode multiMatch = must.addObject().putObject("multi_match");
        multiMatch.put("query", keyword);
        multiMatch.put("type", "best_fields");
        ArrayNode fields = multiMatch.putArray("fields");
        fields.add("title^3");
        fields.add("title.standard^2");
        fields.add("answerText");
        ObjectNode query = root.putObject("query");
        query.set("bool", bool);

        ArrayNode source = root.putArray("_source");
        source.add("id");
        source.add("categoryId");
        source.add("title");
        source.add("tags");
        source.add("difficulty");
        source.add("type");
        source.add("status");

        attachHighlight(root, "title", "answerText");
        return write(root);
    }

    public String buildExperienceQuery(String keyword, int from, int size) {
        ObjectNode root = baseQuery(keyword, from, size);
        ObjectNode bool = root.path("query").path("bool").deepCopy();
        ArrayNode must = bool.withArray("must");
        ObjectNode multiMatch = must.addObject().putObject("multi_match");
        multiMatch.put("query", keyword);
        multiMatch.put("type", "best_fields");
        ArrayNode fields = multiMatch.putArray("fields");
        fields.add("title^3");
        fields.add("content");
        ObjectNode query = root.putObject("query");
        query.set("bool", bool);

        ArrayNode source = root.putArray("_source");
        source.add("id");
        source.add("title");
        source.add("company");
        source.add("role");
        source.add("interviewDate");
        source.add("round");
        source.add("result");
        source.add("likeCount");
        source.add("commentCount");
        source.add("status");

        attachHighlight(root, "title", "content");
        return write(root);
    }

    private ObjectNode baseQuery(String keyword, int from, int size) {
        ObjectNode root = objectMapper.createObjectNode();
        root.put("from", from);
        root.put("size", size);
        root.put("track_total_hits", true);
        ObjectNode query = root.putObject("query");
        ObjectNode bool = query.putObject("bool");
        bool.putArray("must");
        ArrayNode filter = bool.putArray("filter");
        filter.addObject().putObject("term").put("status", 1);
        return root;
    }

    private void attachHighlight(ObjectNode root, String titleField, String bodyField) {
        ObjectNode highlight = root.putObject("highlight");
        ArrayNode preTags = highlight.putArray("pre_tags");
        preTags.add(HighlightSanitizer.MARK_START);
        ArrayNode postTags = highlight.putArray("post_tags");
        postTags.add(HighlightSanitizer.MARK_END);
        ObjectNode fields = highlight.putObject("fields");
        fields.putObject(titleField);
        ObjectNode body = fields.putObject(bodyField);
        body.put("fragment_size", 120);
        body.put("number_of_fragments", 1);
    }

    private String write(ObjectNode root) {
        try {
            return objectMapper.writeValueAsString(root);
        } catch (Exception exception) {
            throw new IllegalStateException("搜索查询构造失败", exception);
        }
    }
}
