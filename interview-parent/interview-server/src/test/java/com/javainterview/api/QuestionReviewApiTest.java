package com.javainterview.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.javainterview.api.ApiTestClient.ApiResponse;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * 题目内容校对：来源/校对筛选与标注留痕。
 */
@SpringBootTest(properties = "wechat.mock-enabled=true")
@AutoConfigureMockMvc
@Transactional
class QuestionReviewApiTest {

    private final ApiTestClient client;

    @Autowired
    QuestionReviewApiTest(MockMvc mockMvc, ObjectMapper objectMapper) {
        this.client = new ApiTestClient(mockMvc, objectMapper);
    }

    @Test
    void should_mark_review_and_filter_by_status() throws Exception {
        String questionId = firstAiQuestionId();

        ApiResponse before = client.get(
                "/api/admin/questions?answerSourceType=2&reviewStatus=0&pageNo=1&pageSize=50",
                client.adminToken());
        assertEquals(0, before.body().path("code").asInt());
        assertTrue(contains(before.body().path("data").path("records"), questionId));

        ApiResponse marked = client.post("/api/admin/questions/" + questionId + "/review",
                client.adminToken(),
                client.writeJson(Map.of("status", 1, "note", "联调校对通过")));
        assertEquals(0, marked.body().path("code").asInt());

        ApiResponse reviewed = client.get(
                "/api/admin/questions?answerSourceType=2&reviewStatus=1&pageNo=1&pageSize=50",
                client.adminToken());
        assertTrue(contains(reviewed.body().path("data").path("records"), questionId));

        ApiResponse pending = client.get(
                "/api/admin/questions?answerSourceType=2&reviewStatus=0&pageNo=1&pageSize=50",
                client.adminToken());
        assertFalse(contains(pending.body().path("data").path("records"), questionId));

        ApiResponse audit = client.get("/api/admin/audit-logs?action=question.review",
                client.adminToken());
        assertTrue(audit.body().path("data").path("total").asInt() >= 1);
        assertTrue(audit.body().path("data").path("records").get(0)
                .path("detail").asText().contains("联调校对通过"));
    }

    @Test
    void should_reject_when_review_status_invalid() throws Exception {
        String questionId = firstAiQuestionId();

        ApiResponse response = client.post("/api/admin/questions/" + questionId + "/review",
                client.adminToken(), client.writeJson(Map.of("status", 3)));

        assertEquals(40000, response.body().path("code").asInt());
    }

    private String firstAiQuestionId() throws Exception {
        ApiResponse response = client.get(
                "/api/admin/questions?answerSourceType=2&reviewStatus=0&pageNo=1&pageSize=1",
                client.adminToken());
        return response.body().path("data").path("records").get(0).path("id").asText();
    }

    private boolean contains(JsonNode records, String questionId) {
        for (JsonNode node : records) {
            if (questionId.equals(node.path("id").asText())) {
                return true;
            }
        }
        return false;
    }
}
