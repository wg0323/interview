package com.javainterview.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.javainterview.api.ApiTestClient.ApiResponse;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * 题库只读接口与后台题目 CRUD、幂等、Outbox。
 */
@SpringBootTest(properties = "wechat.mock-enabled=true")
@AutoConfigureMockMvc
@Transactional
class QuestionApiTest {

    private final ApiTestClient client;
    private final JdbcTemplate jdbcTemplate;

    @Autowired
    QuestionApiTest(MockMvc mockMvc, ObjectMapper objectMapper, JdbcTemplate jdbcTemplate) {
        this.client = new ApiTestClient(mockMvc, objectMapper);
        this.jdbcTemplate = jdbcTemplate;
    }

    @Test
    void should_page_published_questions_when_no_filter() throws Exception {
        ApiResponse response = client.get("/api/app/questions?pageNo=1&pageSize=10", null);

        JsonNode data = response.body().path("data");
        assertEquals(0, response.body().path("code").asInt());
        assertEquals(284, data.path("total").asInt());
        assertEquals(10, data.path("records").size());
        assertEquals("集合", data.path("records").get(0).path("categoryName").asText());
        assertFalse(data.path("records").get(0).path("tags").isEmpty());
    }

    @Test
    void should_filter_questions_when_category_and_difficulty_given() throws Exception {
        ApiResponse response = client.get(
                "/api/app/questions?categoryId=1002&difficulty=2&pageSize=50", null);

        JsonNode data = response.body().path("data");
        assertTrue(data.path("total").asInt() > 0);
        for (JsonNode record : data.path("records")) {
            assertEquals("1002", record.path("categoryId").asText());
            assertEquals(2, record.path("difficulty").asInt());
        }
    }

    @Test
    void should_return_markdown_answer_when_question_detail_queried() throws Exception {
        ApiResponse list = client.get("/api/app/questions?pageSize=1", null);
        String questionId = list.body().path("data").path("records").get(0).path("id").asText();

        ApiResponse detail = client.get("/api/app/questions/" + questionId, null);

        JsonNode data = detail.body().path("data");
        assertEquals(0, detail.body().path("code").asInt());
        assertFalse(data.path("answerMd").asText().isBlank());
        assertFalse(data.path("categoryName").asText().isBlank());
        assertFalse(data.path("tags").isEmpty());
    }

    @Test
    void should_return_404_when_question_absent() throws Exception {
        ApiResponse response = client.get("/api/app/questions/1", null);

        assertEquals(40400, response.body().path("code").asInt());
    }

    @Test
    void should_create_update_and_delete_question_with_outbox_synced() throws Exception {
        String token = client.adminToken();
        JsonNode tags = client.get("/api/admin/tags", token).body().path("data");
        List<Long> tagIds = List.of(Long.valueOf(tags.get(0).path("id").asText()),
                Long.valueOf(tags.get(1).path("id").asText()));
        String title = "测试题目" + UUID.randomUUID().toString().substring(0, 8);

        ApiResponse created = client.post("/api/admin/questions", token,
                questionBody(title, tagIds, 0, "### 回答重点\n草稿答案"));
        assertEquals(0, created.body().path("code").asInt());
        long questionId = Long.parseLong(created.body().path("data").path("id").asText());
        assertEquals(2, countQuestionTags(questionId));
        assertEquals(1, countOutbox(questionId, 1));

        ApiResponse draftDetail = client.get("/api/app/questions/" + questionId, null);
        assertEquals(40400, draftDetail.body().path("code").asInt());

        String updatedTitle = title + "已发布";
        ApiResponse updated = client.put("/api/admin/questions/" + questionId, token,
                questionBody(updatedTitle, tagIds, 1, "### 回答重点\n正式答案内容"),
                "test-" + UUID.randomUUID());
        assertEquals(0, updated.body().path("code").asInt());
        assertEquals(1, updated.body().path("data").path("status").asInt());
        assertEquals(2, countQuestionTags(questionId));
        assertEquals(2, countOutbox(questionId, 1));

        ApiResponse publishedDetail = client.get("/api/app/questions/" + questionId, null);
        assertEquals(updatedTitle, publishedDetail.body().path("data").path("title").asText());
        assertTrue(publishedDetail.body().path("data").path("answerMd").asText()
                .contains("正式答案内容"));

        ApiResponse deleted = client.delete("/api/admin/questions/" + questionId, token);
        assertEquals(0, deleted.body().path("code").asInt());
        assertEquals(2, countOutbox(questionId, 1));
        assertEquals(1, countOutbox(questionId, 2));
        assertEquals(40400,
                client.get("/api/app/questions/" + questionId, null).body().path("code").asInt());
    }

    private String questionBody(String title, List<Long> tagIds, int status, String answerMd)
            throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("categoryId", 1002);
        body.put("title", title);
        body.put("difficulty", 1);
        body.put("type", 1);
        body.put("tagIds", tagIds);
        body.put("answerMd", answerMd);
        body.put("status", status);
        return client.writeJson(body);
    }

    private int countQuestionTags(long questionId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM question_tag WHERE question_id = ?", Integer.class, questionId);
        return count == null ? 0 : count;
    }

    private int countOutbox(long questionId, int operation) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM outbox_event WHERE aggregate_type = '1' "
                        + "AND aggregate_id = ? AND operation = ?",
                Integer.class, questionId, operation);
        return count == null ? 0 : count;
    }
}
