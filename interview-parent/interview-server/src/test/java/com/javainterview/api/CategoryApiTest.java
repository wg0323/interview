package com.javainterview.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.javainterview.api.ApiTestClient.ApiResponse;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * 分类只读接口与后台分类管理。
 */
@SpringBootTest(properties = "wechat.mock-enabled=true")
@AutoConfigureMockMvc
@Transactional
class CategoryApiTest {

    private final ApiTestClient client;

    @Autowired
    CategoryApiTest(MockMvc mockMvc, ObjectMapper objectMapper) {
        this.client = new ApiTestClient(mockMvc, objectMapper);
    }

    @Test
    void should_return_six_online_categories_when_scope_home() throws Exception {
        ApiResponse response = client.get("/api/app/categories?scope=home", null);

        JsonNode data = response.body().path("data");
        assertEquals(0, response.body().path("code").asInt());
        assertEquals(6, data.size());
        assertEquals("Java 基础", data.get(0).path("name").asText());
        assertTrue(data.get(0).path("questionCount").isMissingNode());
    }

    @Test
    void should_return_all_online_and_upcoming_categories_when_scope_all() throws Exception {
        ApiResponse response = client.get("/api/app/categories?scope=all", null);

        JsonNode data = response.body().path("data");
        assertEquals(15, data.size());
        assertEquals("Java 基础", data.get(0).path("name").asText());
    }

    @Test
    void should_reject_unknown_scope_when_querying_categories() throws Exception {
        ApiResponse response = client.get("/api/app/categories?scope=unknown", null);

        assertEquals(40000, response.body().path("code").asInt());
    }

    @Test
    void should_return_question_count_when_admin_lists_categories() throws Exception {
        String token = client.adminToken();

        ApiResponse response = client.get("/api/admin/categories", token);

        JsonNode data = response.body().path("data");
        assertEquals(15, data.size());
        assertEquals("Java 基础", data.get(0).path("name").asText());
        assertTrue(data.get(0).path("questionCount").asInt() > 0);
    }

    @Test
    void should_replay_same_result_and_reject_mismatched_digest_when_idempotent() throws Exception {
        String token = client.adminToken();
        String name = "测试分类" + UUID.randomUUID().toString().substring(0, 8);
        String key = "test-" + UUID.randomUUID();
        String body = categoryBody(name, 999);

        ApiResponse first = client.post("/api/admin/categories", token, body, key);
        assertEquals(0, first.body().path("code").asInt());
        String categoryId = first.body().path("data").path("id").asText();

        ApiResponse replay = client.post("/api/admin/categories", token, body, key);
        assertEquals(200, replay.status());
        assertEquals(categoryId, replay.body().path("data").path("id").asText());

        ApiResponse mismatch = client.post("/api/admin/categories", token,
                categoryBody(name, 1000), key);
        assertEquals(422, mismatch.status());
    }

    @Test
    void should_return_400_when_idempotency_key_missing() throws Exception {
        String token = client.adminToken();
        String body = categoryBody("缺key分类" + UUID.randomUUID().toString().substring(0, 8), 999);

        ApiResponse response = client.postWithoutKey("/api/admin/categories", token, body);

        assertEquals(400, response.status());
        assertEquals(400, response.body().path("code").asInt());
    }

    @Test
    void should_return_400_when_content_digest_invalid() throws Exception {
        String token = client.adminToken();
        String body = categoryBody("非法摘要分类" + UUID.randomUUID().toString().substring(0, 8), 999);

        ApiResponse response = client.postWithRawDigest("/api/admin/categories", token, body,
                "test-" + UUID.randomUUID(), "md5=abc");

        assertEquals(400, response.status());
        assertEquals(400, response.body().path("code").asInt());
    }

    @Test
    void should_recreate_category_with_same_name_after_delete() throws Exception {
        String token = client.adminToken();
        String name = "可重建分类" + UUID.randomUUID().toString().substring(0, 8);
        String categoryId = client.post("/api/admin/categories", token,
                categoryBody(name, 999)).body().path("data").path("id").asText();

        ApiResponse deleted = client.delete("/api/admin/categories/" + categoryId, token);
        assertEquals(0, deleted.body().path("code").asInt());

        ApiResponse recreated = client.post("/api/admin/categories", token,
                categoryBody(name, 999));
        assertEquals(0, recreated.body().path("code").asInt());
    }

    @Test
    void should_release_key_when_business_fails() throws Exception {
        String token = client.adminToken();
        String name = "重复分类" + UUID.randomUUID().toString().substring(0, 8);
        assertEquals(0, client.post("/api/admin/categories", token,
                categoryBody(name, 999)).body().path("code").asInt());

        String key = "test-" + UUID.randomUUID();
        ApiResponse failed = client.post("/api/admin/categories", token,
                categoryBody(name, 1000), key);
        assertEquals(40900, failed.body().path("code").asInt());

        ApiResponse retry = client.post("/api/admin/categories", token,
                categoryBody(name + "二", 1000), key);
        assertEquals(0, retry.body().path("code").asInt());
    }

    @Test
    void should_refuse_delete_when_category_has_questions() throws Exception {
        String token = client.adminToken();

        ApiResponse response = client.delete("/api/admin/categories/1001", token);

        assertEquals(200, response.status());
        assertEquals(40900, response.body().path("code").asInt());
    }

    private String categoryBody(String name, int sort) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("description", "接口测试分类");
        body.put("imageUrl", "");
        body.put("sort", sort);
        body.put("status", 1);
        return client.writeJson(body);
    }
}
