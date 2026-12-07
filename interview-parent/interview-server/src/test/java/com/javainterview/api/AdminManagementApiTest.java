package com.javainterview.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.javainterview.api.ApiTestClient.ApiResponse;
import com.javainterview.common.constant.RedisKeyConstant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * 后台管理：用户检索/详情/处罚、操作日志查询、敏感词维护与即时生效。
 */
@SpringBootTest(properties = "wechat.mock-enabled=true")
@AutoConfigureMockMvc
@Transactional
class AdminManagementApiTest {

    private static final String MOCK_SMS_CODE = "123456";

    private final ApiTestClient client;
    private final RedissonClient redissonClient;
    private final List<String> userIds = new ArrayList<>();

    @Autowired
    AdminManagementApiTest(MockMvc mockMvc, ObjectMapper objectMapper,
                           RedissonClient redissonClient) {
        this.client = new ApiTestClient(mockMvc, objectMapper);
        this.redissonClient = redissonClient;
    }

    @AfterEach
    void cleanRedisKeys() {
        for (String userId : userIds) {
            redissonClient.getBucket(RedisKeyConstant.SMS_PHONE_CODE + userId,
                    StringCodec.INSTANCE).delete();
            redissonClient.getAtomicLong(RedisKeyConstant.SMS_PHONE_FAIL + userId).delete();
            redissonClient.getRateLimiter(
                    RedisKeyConstant.RATE_LIMIT + "sms:phone:" + userId).delete();
            redissonClient.getRateLimiter(
                    RedisKeyConstant.RATE_LIMIT + "sms:phone:daily:" + userId).delete();
        }
    }

    @Test
    void should_reject_when_not_admin() throws Exception {
        String token = loginBound();

        ApiResponse response = client.get("/api/admin/users", token);

        assertEquals(403, response.status());
    }

    @Test
    void should_filter_user_by_phone_last4() throws Exception {
        String token = loginBound("139", "1234");
        String userId = client.get("/api/app/me", token).body().path("data").path("id").asText();

        ApiResponse response = client.get("/api/admin/users?keyword=1234",
                client.adminToken());

        assertTrue(listContains(response.body(), userId));
    }

    @Test
    void should_return_content_counts_when_detail() throws Exception {
        String token = loginBound();
        String userId = client.get("/api/app/me", token).body().path("data").path("id").asText();
        createExperience(token);
        createComment(token, sampleQuestionId(), "统计用评论");

        ApiResponse response = client.get("/api/admin/users/" + userId, client.adminToken());

        assertEquals(0, response.body().path("code").asInt());
        assertTrue(response.body().path("data").path("experienceCount").asInt() >= 1);
        assertTrue(response.body().path("data").path("commentCount").asInt() >= 1);
        assertTrue(response.body().path("data").path("phoneBound").asBoolean());
    }

    @Test
    void should_mute_user_and_write_audit_log() throws Exception {
        String token = loginBound();
        String userId = client.get("/api/app/me", token).body().path("data").path("id").asText();

        ApiResponse punished = client.post("/api/admin/users/" + userId + "/punish",
                client.adminToken(), client.writeJson(Map.of("type", "mute7",
                        "reason", "多次发布广告")));
        ApiResponse publish = client.post("/api/app/experiences", token,
                client.writeJson(experienceForm()));
        ApiResponse logs = client.get("/api/admin/audit-logs?action=user.punish",
                client.adminToken());

        assertEquals(0, punished.body().path("code").asInt());
        assertEquals(40300, publish.body().path("code").asInt());
        assertTrue(logs.body().path("data").path("total").asInt() >= 1);
        assertEquals("admin", logs.body().path("data").path("records").get(0)
                .path("adminName").asText());
        assertTrue(logs.body().path("data").path("records").get(0)
                .path("detail").asText().contains("mute7"));
    }

    @Test
    void should_reject_when_punish_type_invalid() throws Exception {
        String token = loginBound();
        String userId = client.get("/api/app/me", token).body().path("data").path("id").asText();

        ApiResponse response = client.post("/api/admin/users/" + userId + "/punish",
                client.adminToken(), client.writeJson(Map.of("type", "unknown")));

        assertEquals(40000, response.body().path("code").asInt());
    }

    @Test
    void should_presign_answer_image_when_admin() throws Exception {
        ApiResponse response = client.post("/api/admin/storage/images/presign",
                client.adminToken(), client.writeJson(Map.of("contentType", "image/png")));

        assertEquals(0, response.body().path("code").asInt());
        assertTrue(response.body().path("data").path("objectKey").asText()
                .startsWith("images/"));
        assertTrue(response.body().path("data").path("publicUrl").asText()
                .contains("/images/"));
    }

    @Test
    void should_reject_presign_when_content_type_invalid() throws Exception {
        ApiResponse response = client.post("/api/admin/storage/images/presign",
                client.adminToken(), client.writeJson(Map.of("contentType", "application/pdf")));

        assertEquals(40000, response.body().path("code").asInt());
    }

    @Test
    void should_take_effect_immediately_when_sensitive_word_added() throws Exception {
        String token = loginBound();
        String word = "zz敏感词" + UUID.randomUUID().toString().substring(0, 6);
        String questionId = sampleQuestionId();

        ApiResponse created = client.post("/api/admin/sensitive-words", client.adminToken(),
                client.writeJson(Map.of("word", word, "status", 1)));
        createComment(token, questionId, "这段包含" + word + "内容");
        ApiResponse list = client.get("/api/app/comments?targetType=1&targetId=" + questionId,
                null);
        ApiResponse mine = client.get("/api/app/me/comments", token);

        assertEquals(0, created.body().path("code").asInt());
        assertEquals(0, list.body().path("data").path("total").asInt());
        assertEquals(0, mine.body().path("data").path("records").get(0)
                .path("status").asInt());
    }

    @Test
    void should_reject_duplicate_sensitive_word() throws Exception {
        String word = "zz重复词" + UUID.randomUUID().toString().substring(0, 6);
        Map<String, Object> body = Map.of("word", word, "status", 1);

        ApiResponse first = client.post("/api/admin/sensitive-words", client.adminToken(),
                client.writeJson(body));
        ApiResponse second = client.post("/api/admin/sensitive-words", client.adminToken(),
                client.writeJson(body));

        assertEquals(0, first.body().path("code").asInt());
        assertEquals(40000, second.body().path("code").asInt());
    }

    @Test
    void should_allow_comment_when_sensitive_word_deleted() throws Exception {
        String token = loginBound();
        String word = "zz临时词" + UUID.randomUUID().toString().substring(0, 6);
        String questionId = sampleQuestionId();
        String wordId = client.post("/api/admin/sensitive-words", client.adminToken(),
                client.writeJson(Map.of("word", word, "status", 1)))
                .body().path("data").asText();

        client.delete("/api/admin/sensitive-words/" + wordId, client.adminToken());
        createComment(token, questionId, "这段包含" + word + "内容");
        ApiResponse list = client.get("/api/app/comments?targetType=1&targetId=" + questionId,
                null);

        assertEquals(1, list.body().path("data").path("total").asInt());
    }

    private void createComment(String token, String questionId, String content) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("targetType", 1);
        body.put("targetId", questionId);
        body.put("content", content);
        body.put("correctionType", 1);
        ApiResponse response = client.post("/api/app/comments", token, client.writeJson(body));
        assertEquals(0, response.body().path("code").asInt());
    }

    private String createExperience(String token) throws Exception {
        ApiResponse response = client.post("/api/app/experiences", token,
                client.writeJson(experienceForm()));
        assertEquals(0, response.body().path("code").asInt());
        return response.body().path("data").asText();
    }

    private Map<String, Object> experienceForm() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("company", "某互联网公司");
        body.put("companyAnonymous", false);
        body.put("role", "Java 后端开发");
        body.put("round", "二面");
        body.put("result", 0);
        body.put("content", "后台管理测试用面经正文。");
        body.put("tagIds", List.of());
        body.put("questionIds", List.of());
        body.put("supplements", List.of());
        return body;
    }

    private String loginBound() throws Exception {
        return loginBound("138", null);
    }

    private String loginBound(String prefix, String last4) throws Exception {
        ApiResponse login = client.loginApp("test-code-" + UUID.randomUUID());
        userIds.add(login.body().path("data").path("user").path("id").asText());
        String token = login.body().path("data").path("accessToken").asText();
        String middle = String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
        String phone = prefix + middle + (last4 == null
                ? String.format("%04d", ThreadLocalRandom.current().nextInt(10000)) : last4);
        client.post("/api/app/me/phone/code", token, client.writeJson(Map.of("phone", phone)));
        ApiResponse bind = client.post("/api/app/me/phone", token,
                client.writeJson(Map.of("phone", phone, "code", MOCK_SMS_CODE)));
        assertEquals(0, bind.body().path("code").asInt());
        return token;
    }

    private String sampleQuestionId() throws Exception {
        JsonNode records = client.get("/api/app/questions?pageNo=1&pageSize=1", null)
                .body().path("data").path("records");
        assertFalse(records.isEmpty());
        return records.get(0).path("id").asText();
    }

    private boolean listContains(JsonNode body, String userId) {
        for (JsonNode node : body.path("data").path("records")) {
            if (userId.equals(node.path("id").asText())) {
                return true;
            }
        }
        return false;
    }
}
