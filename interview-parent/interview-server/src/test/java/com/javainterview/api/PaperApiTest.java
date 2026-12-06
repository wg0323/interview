package com.javainterview.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.javainterview.api.ApiTestClient.ApiResponse;
import com.javainterview.common.constant.RedisKeyConstant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * 题单接口：登录校验、抽取分支、快照详情与幂等重放。
 */
@SpringBootTest(properties = "wechat.mock-enabled=true")
@AutoConfigureMockMvc
@Transactional
class PaperApiTest {

    private static final String PAPERS_URL = "/api/app/papers";

    private final ApiTestClient client;
    private final RedissonClient redissonClient;
    private final List<String> userIds = new ArrayList<>();

    @Autowired
    PaperApiTest(MockMvc mockMvc, ObjectMapper objectMapper, RedissonClient redissonClient) {
        this.client = new ApiTestClient(mockMvc, objectMapper);
        this.redissonClient = redissonClient;
    }

    @AfterEach
    void cleanRateLimitKeys() {
        for (String userId : userIds) {
            redissonClient.getRateLimiter(
                    RedisKeyConstant.RATE_LIMIT + "paper:generate:" + userId).delete();
        }
    }

    @Test
    void should_return_401_when_generate_without_token() throws Exception {
        ApiResponse response = client.post(PAPERS_URL, null,
                client.writeJson(Map.of("categoryIds", List.of("1"), "count", 5)));

        assertEquals(401, response.status());
    }

    @Test
    void should_generate_paper_when_two_categories_selected() throws Exception {
        String token = login();
        List<String> categoryIds = onlineCategoryIds();

        ApiResponse response = generate(token, categoryIds.subList(0, 2), 5);

        assertEquals(0, response.body().path("code").asInt());
        assertTrue(response.body().path("data").path("hasFullCategoryCoverage").asBoolean());
        assertFalse(response.body().path("data").path("shortage").asBoolean());
        assertEquals(5, response.body().path("data").path("itemCount").asInt());
        assertEquals(5, response.body().path("data").path("items").size());
        assertFalse(response.body().path("data").path("items").get(0).path("title").asText().isEmpty());
    }

    @Test
    void should_mark_incomplete_coverage_when_count_less_than_categories() throws Exception {
        String token = login();
        List<String> categoryIds = onlineCategoryIds();

        ApiResponse response = generate(token, categoryIds, 5);

        assertEquals(0, response.body().path("code").asInt());
        assertEquals(5, response.body().path("data").path("itemCount").asInt());
        assertFalse(response.body().path("data").path("hasFullCategoryCoverage").asBoolean());
        assertFalse(response.body().path("data").path("shortage").asBoolean());
    }

    @Test
    void should_mark_shortage_when_single_category_not_enough() throws Exception {
        String token = login();
        String categoryId = categoryIdByName("后端场景");

        ApiResponse response = generate(token, List.of(categoryId), 20);

        assertEquals(0, response.body().path("code").asInt());
        assertTrue(response.body().path("data").path("shortage").asBoolean());
        assertTrue(response.body().path("data").path("itemCount").asInt() < 20);
        assertEquals(response.body().path("data").path("itemCount").asInt(),
                response.body().path("data").path("items").size());
    }

    @Test
    void should_reject_when_count_not_allowed() throws Exception {
        String token = login();

        ApiResponse response = generate(token, onlineCategoryIds().subList(0, 1), 7);

        assertEquals(40000, response.body().path("code").asInt());
    }

    @Test
    void should_reject_when_category_absent() throws Exception {
        String token = login();

        ApiResponse response = generate(token, List.of("999999"), 5);

        assertEquals(40000, response.body().path("code").asInt());
    }

    @Test
    void should_get_detail_without_token() throws Exception {
        String token = login();
        List<String> categoryIds = onlineCategoryIds();
        String paperId = generate(token, categoryIds.subList(0, 2), 5)
                .body().path("data").path("id").asText();

        ApiResponse response = client.get(PAPERS_URL + "/" + paperId, null);

        assertEquals(0, response.body().path("code").asInt());
        assertEquals(5, response.body().path("data").path("items").size());
        assertTrue(response.body().path("data").path("items").get(0).path("offline").isBoolean());
        assertEquals(2, response.body().path("data").path("categoryIds").size());
    }

    @Test
    void should_return_404_when_paper_absent() throws Exception {
        ApiResponse response = client.get(PAPERS_URL + "/999999999999", null);

        assertEquals(40400, response.body().path("code").asInt());
    }

    @Test
    void should_replay_same_paper_when_same_idempotency_key() throws Exception {
        String token = login();
        String body = client.writeJson(Map.of(
                "categoryIds", onlineCategoryIds().subList(0, 2), "count", 5));
        String key = "paper-replay-" + UUID.randomUUID();

        ApiResponse first = client.post(PAPERS_URL, token, body, key);
        ApiResponse second = client.post(PAPERS_URL, token, body, key);

        assertEquals(0, first.body().path("code").asInt());
        assertEquals(first.body().path("data").path("id").asText(),
                second.body().path("data").path("id").asText());
    }

    private ApiResponse generate(String token, List<String> categoryIds, int count)
            throws Exception {
        return client.post(PAPERS_URL, token,
                client.writeJson(Map.of("categoryIds", categoryIds, "count", count)));
    }

    private String login() throws Exception {
        ApiResponse response = client.loginApp("test-code-" + UUID.randomUUID());
        userIds.add(response.body().path("data").path("user").path("id").asText());
        return response.body().path("data").path("accessToken").asText();
    }

    private List<String> onlineCategoryIds() throws Exception {
        JsonNode categories = client.get("/api/app/categories?scope=all", null)
                .body().path("data");
        List<String> ids = new ArrayList<>();
        for (JsonNode category : categories) {
            if (category.path("status").asInt() == 1) {
                ids.add(category.path("id").asText());
            }
        }
        assertTrue(ids.size() >= 2);
        return ids;
    }

    private String categoryIdByName(String name) throws Exception {
        JsonNode categories = client.get("/api/app/categories?scope=all", null)
                .body().path("data");
        for (JsonNode category : categories) {
            if (name.equals(category.path("name").asText())) {
                return category.path("id").asText();
            }
        }
        fail("分类不存在: " + name);
        return "";
    }
}
