package com.javainterview.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
 * 站内通知与举报：四类通知触发、未读数、举报去重、自动隐藏与处置。
 */
@SpringBootTest(properties = "wechat.mock-enabled=true")
@AutoConfigureMockMvc
@Transactional
class NotificationReportApiTest {

    private static final String MESSAGES = "/api/app/me/messages";
    private static final String REPORTS = "/api/app/reports";
    private static final String MOCK_SMS_CODE = "123456";

    private final ApiTestClient client;
    private final RedissonClient redissonClient;
    private final List<String> userIds = new ArrayList<>();

    @Autowired
    NotificationReportApiTest(MockMvc mockMvc, ObjectMapper objectMapper,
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
    void should_notify_parent_author_when_replied_and_read_all() throws Exception {
        String questionId = sampleQuestionId();
        String ownerToken = loginBound();
        String replyToken = loginBound();
        String topId = createComment(ownerToken, questionId, "一级评论内容", 1);
        createComment(replyToken, questionId, "回复内容", null, topId);

        ApiResponse messages = client.get(MESSAGES, ownerToken);
        ApiResponse profileBefore = client.get("/api/app/me", ownerToken);
        client.post(MESSAGES + "/read-all", ownerToken, "");
        ApiResponse profileAfter = client.get("/api/app/me", ownerToken);

        assertEquals(1, messages.body().path("data").path("total").asInt());
        assertEquals(1, messages.body().path("data").path("records").get(0).path("type").asInt());
        assertTrue(profileBefore.body().path("data").path("unreadMessageCount").asLong() >= 1);
        assertEquals(0, profileAfter.body().path("data").path("unreadMessageCount").asLong());
    }

    @Test
    void should_notify_author_when_experience_approved() throws Exception {
        String ownerToken = loginBound();
        String experienceId = createExperience(ownerToken);

        approve(experienceId);

        ApiResponse messages = client.get(MESSAGES, ownerToken);
        JsonNode record = messages.body().path("data").path("records").get(0);
        assertEquals(2, record.path("type").asInt());
        assertEquals("面经已发布", record.path("title").asText());
    }

    @Test
    void should_notify_author_when_experience_rejected() throws Exception {
        String ownerToken = loginBound();
        String experienceId = createExperience(ownerToken);

        client.post("/api/admin/experiences/" + experienceId + "/reject", client.adminToken(),
                client.writeJson(Map.of("reason", "正文信息不完整")));

        ApiResponse messages = client.get(MESSAGES, ownerToken);
        JsonNode record = messages.body().path("data").path("records").get(0);
        assertEquals(2, record.path("type").asInt());
        assertTrue(record.path("content").asText().contains("正文信息不完整"));
    }

    @Test
    void should_notify_commenter_when_correction_marked() throws Exception {
        String questionId = sampleQuestionId();
        String commenterToken = loginBound();
        String commentId = createComment(commenterToken, questionId, "答案这里写错了", 1);

        client.post("/api/admin/comments/" + commentId + "/correction", client.adminToken(),
                client.writeJson(Map.of("correctionStatus", 1)));

        ApiResponse messages = client.get(MESSAGES, commenterToken);
        JsonNode record = messages.body().path("data").path("records").get(0);
        assertEquals(3, record.path("type").asInt());
    }

    @Test
    void should_reject_duplicate_report_within_24_hours() throws Exception {
        String ownerToken = loginBound();
        String experienceId = createExperience(ownerToken);
        approve(experienceId);
        String reporterToken = loginBound();
        Map<String, Object> body = reportBody(1, experienceId, 2, "内容不实");

        ApiResponse first = client.post(REPORTS, reporterToken, client.writeJson(body));
        ApiResponse second = client.post(REPORTS, reporterToken, client.writeJson(body));

        assertEquals(0, first.body().path("code").asInt());
        assertEquals(40000, second.body().path("code").asInt());
    }

    @Test
    void should_hide_experience_when_illegal_reported() throws Exception {
        String ownerToken = loginBound();
        String experienceId = createExperience(ownerToken);
        approve(experienceId);
        String reporterToken = loginBound();

        ApiResponse created = client.post(REPORTS, reporterToken,
                client.writeJson(reportBody(1, experienceId, 6, "")));
        ApiResponse detail = client.get("/api/app/experiences/" + experienceId, null);

        assertEquals(0, created.body().path("code").asInt());
        assertEquals(40400, detail.body().path("code").asInt());
    }

    @Test
    void should_hide_comment_when_illegal_reported() throws Exception {
        String questionId = sampleQuestionId();
        String commenterToken = loginBound();
        createComment(commenterToken, questionId, "违规评论", 4);
        String reporterToken = loginBound();

        ApiResponse created = client.post(REPORTS, reporterToken,
                client.writeJson(reportBody(2, firstCommentId(commenterToken, questionId), 6, "")));
        ApiResponse list = client.get("/api/app/comments?targetType=1&targetId=" + questionId,
                null);

        assertEquals(0, created.body().path("code").asInt());
        assertEquals(0, list.body().path("data").path("total").asInt());
    }

    @Test
    void should_notify_reporter_and_ban_author_when_disposed() throws Exception {
        String ownerCode = "test-code-" + UUID.randomUUID();
        String ownerToken = loginBound(ownerCode);
        String ownerId = client.get("/api/app/me", ownerToken).body().path("data").path("id").asText();
        String experienceId = createExperience(ownerToken);
        approve(experienceId);
        String reporterToken = loginBound();

        ApiResponse created = client.post(REPORTS, reporterToken,
                client.writeJson(reportBody(1, experienceId, 2, "辱骂攻击")));
        String reportId = created.body().path("data").asText();
        Map<String, Object> handle = new LinkedHashMap<>();
        handle.put("action", "dispose");
        handle.put("punishType", "ban");
        handle.put("punishReason", "多次违规");
        ApiResponse handled = client.post("/api/admin/reports/" + reportId + "/handle",
                client.adminToken(), client.writeJson(handle));

        ApiResponse messages = client.get(MESSAGES, reporterToken);
        ApiResponse detail = client.get("/api/admin/users/" + ownerId, client.adminToken());

        assertEquals(0, handled.body().path("code").asInt());
        assertEquals(4, messages.body().path("data").path("records").get(0).path("type").asInt());
        assertEquals(2, detail.body().path("data").path("status").asInt());
    }

    @Test
    void should_notify_reporter_when_rejected() throws Exception {
        String ownerToken = loginBound();
        String experienceId = createExperience(ownerToken);
        approve(experienceId);
        String reporterToken = loginBound();
        String reportId = client.post(REPORTS, reporterToken,
                client.writeJson(reportBody(1, experienceId, 4, "内容不实")))
                .body().path("data").asText();

        client.post("/api/admin/reports/" + reportId + "/handle", client.adminToken(),
                client.writeJson(Map.of("action", "reject")));

        JsonNode record = client.get(MESSAGES, reporterToken)
                .body().path("data").path("records").get(0);
        assertEquals(4, record.path("type").asInt());
        assertEquals("举报未通过", record.path("title").asText());
    }

    @Test
    void should_reject_publish_when_author_muted() throws Exception {
        String ownerCode = "test-code-" + UUID.randomUUID();
        String ownerToken = loginBound(ownerCode);
        String experienceId = createExperience(ownerToken);
        approve(experienceId);
        String reporterToken = loginBound();
        String reportId = client.post(REPORTS, reporterToken,
                client.writeJson(reportBody(1, experienceId, 2, "辱骂攻击")))
                .body().path("data").asText();
        client.post("/api/admin/reports/" + reportId + "/handle", client.adminToken(),
                client.writeJson(Map.of("action", "dispose", "punishType", "mute7")));

        ApiResponse publish = client.post("/api/app/experiences", ownerToken,
                client.writeJson(experienceForm()));

        assertEquals(40300, publish.body().path("code").asInt());
    }

    private Map<String, Object> reportBody(int targetType, String targetId, int reasonType,
                                           String reasonText) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("targetType", targetType);
        body.put("targetId", targetId);
        body.put("reasonType", reasonType);
        body.put("reasonText", reasonText);
        return body;
    }

    private String createComment(String token, String questionId, String content,
                                 Integer correctionType) throws Exception {
        return createComment(token, questionId, content, correctionType, null);
    }

    private String createComment(String token, String questionId, String content,
                                 Integer correctionType, String parentId) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("targetType", 1);
        body.put("targetId", questionId);
        body.put("content", content);
        if (correctionType != null) {
            body.put("correctionType", correctionType);
        }
        if (parentId != null) {
            body.put("parentId", parentId);
        }
        ApiResponse response = client.post("/api/app/comments", token, client.writeJson(body));
        assertEquals(0, response.body().path("code").asInt());
        return response.body().path("data").asText();
    }

    private String firstCommentId(String token, String questionId) throws Exception {
        JsonNode records = client.get("/api/app/comments?targetType=1&targetId=" + questionId, null)
                .body().path("data").path("records");
        assertTrue(records.size() >= 1);
        return records.get(0).path("id").asText();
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
        body.put("content", "通知与举报测试用面经正文。");
        body.put("tagIds", List.of());
        body.put("questionIds", List.of());
        body.put("supplements", List.of());
        return body;
    }

    private void approve(String experienceId) throws Exception {
        ApiResponse response = client.post("/api/admin/experiences/" + experienceId + "/approve",
                client.adminToken(), "");
        assertEquals(0, response.body().path("code").asInt());
    }

    private String loginBound() throws Exception {
        return loginBound("test-code-" + UUID.randomUUID());
    }

    private String loginBound(String code) throws Exception {
        ApiResponse login = client.loginApp(code);
        userIds.add(login.body().path("data").path("user").path("id").asText());
        String token = login.body().path("data").path("accessToken").asText();
        String phone = "135" + String.format("%08d",
                ThreadLocalRandom.current().nextInt(100_000_000));
        client.post("/api/app/me/phone/code", token, client.writeJson(Map.of("phone", phone)));
        ApiResponse bind = client.post("/api/app/me/phone", token,
                client.writeJson(Map.of("phone", phone, "code", MOCK_SMS_CODE)));
        assertEquals(0, bind.body().path("code").asInt());
        return token;
    }

    private String sampleQuestionId() throws Exception {
        JsonNode records = client.get("/api/app/questions?pageNo=1&pageSize=1", null)
                .body().path("data").path("records");
        assertNotNull(records);
        assertFalse(records.isEmpty());
        return records.get(0).path("id").asText();
    }
}
