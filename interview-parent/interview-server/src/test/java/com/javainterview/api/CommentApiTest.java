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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * 评论接口：纠错类型、一级回复、删除级联、审核转正与纠错聚合。
 */
@SpringBootTest(properties = "wechat.mock-enabled=true")
@AutoConfigureMockMvc
@Transactional
class CommentApiTest {

    private static final String COMMENTS = "/api/app/comments";
    private static final String MOCK_SMS_CODE = "123456";

    private final ApiTestClient client;
    private final RedissonClient redissonClient;
    private final JdbcTemplate jdbcTemplate;
    private final List<String> userIds = new ArrayList<>();

    @Autowired
    CommentApiTest(MockMvc mockMvc, ObjectMapper objectMapper, RedissonClient redissonClient,
                   JdbcTemplate jdbcTemplate) {
        this.client = new ApiTestClient(mockMvc, objectMapper);
        this.redissonClient = redissonClient;
        this.jdbcTemplate = jdbcTemplate;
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
    void should_publish_correction_when_question_comment_created() throws Exception {
        String token = loginBound();
        String questionId = sampleQuestionId();

        ApiResponse created = createComment(token, 1, questionId, "这里的扩容阈值写错了", 1, null);
        ApiResponse list = client.get(COMMENTS + "?targetType=1&targetId=" + questionId, null);

        assertEquals(0, created.body().path("code").asInt());
        assertEquals(1, list.body().path("data").path("total").asInt());
        assertEquals(1, list.body().path("data").path("records").get(0)
                .path("correctionType").asInt());
        assertEquals(0, list.body().path("data").path("records").get(0)
                .path("correctionStatus").asInt());
    }

    @Test
    void should_reject_when_correction_type_missing() throws Exception {
        String token = loginBound();

        ApiResponse response = createComment(token, 1, sampleQuestionId(), "少传纠错类型", null, null);

        assertEquals(40000, response.body().path("code").asInt());
    }

    @Test
    void should_reject_when_comment_without_phone() throws Exception {
        String token = loginUnbound();

        ApiResponse response = createComment(token, 1, sampleQuestionId(), "未绑定手机号", 1, null);

        assertEquals(40300, response.body().path("code").asInt());
    }

    @Test
    void should_hide_replies_when_top_comment_deleted() throws Exception {
        String questionId = sampleQuestionId();
        String ownerToken = loginBound();
        String replyToken = loginBound();
        String topId = createCommentId(ownerToken, 1, questionId, "一级评论", 1, null);
        createComment(replyToken, 1, questionId, "回复一级评论", null, topId);

        ApiResponse deleted = client.delete(COMMENTS + "/" + topId, ownerToken);
        ApiResponse list = client.get(COMMENTS + "?targetType=1&targetId=" + questionId, null);

        assertEquals(0, deleted.body().path("code").asInt());
        assertEquals(0, list.body().path("data").path("total").asInt());
    }

    @Test
    void should_reject_when_reply_to_reply() throws Exception {
        String questionId = sampleQuestionId();
        String firstToken = loginBound();
        String secondToken = loginBound();
        String topId = createCommentId(firstToken, 1, questionId, "一级评论", 1, null);
        String replyId = createCommentId(secondToken, 1, questionId, "回复一级评论", null, topId);

        ApiResponse response = createComment(firstToken, 1, questionId, "回复的回复", null, replyId);

        assertEquals(40000, response.body().path("code").asInt());
    }

    @Test
    void should_mark_fixed_when_admin_marks_correction() throws Exception {
        String token = loginBound();
        String questionId = sampleQuestionId();
        String commentId = createCommentId(token, 1, questionId, "答案数字写错了", 1, null);

        ApiResponse before = client.get("/api/admin/corrections", client.adminToken());
        JsonNode group = findGroup(before.body(), questionId);
        assertNotNull(group);
        assertTrue(group.path("pendingCount").asInt() >= 1);

        ApiResponse marked = client.post("/api/admin/comments/" + commentId + "/correction",
                client.adminToken(), client.writeJson(Map.of("correctionStatus", 1)));
        ApiResponse list = client.get(COMMENTS + "?targetType=1&targetId=" + questionId, null);

        assertEquals(0, marked.body().path("code").asInt());
        assertEquals(1, list.body().path("data").path("records").get(0)
                .path("correctionStatus").asInt());
        Integer audits = jdbcTemplate.queryForObject(
                "select count(*) from audit_log where action = 'comment.correction' and target_id = ?",
                Integer.class, Long.valueOf(commentId));
        assertNotNull(audits);
        assertTrue(audits >= 1);
    }

    @Test
    void should_change_comment_count_when_experience_commented() throws Exception {
        String ownerToken = loginBound();
        String experienceId = publishedExperience(ownerToken);
        String commenterToken = loginBound();

        String commentId = createCommentId(commenterToken, 2, experienceId, "面经很有帮助", null, null);
        ApiResponse detailAfterCreate = client.get("/api/app/experiences/" + experienceId, null);
        client.delete(COMMENTS + "/" + commentId, commenterToken);
        ApiResponse detailAfterDelete = client.get("/api/app/experiences/" + experienceId, null);

        assertEquals(1, detailAfterCreate.body().path("data").path("commentCount").asInt());
        assertEquals(0, detailAfterDelete.body().path("data").path("commentCount").asInt());
    }

    @Test
    void should_show_pending_comment_after_admin_approves() throws Exception {
        String token = loginBound();
        String questionId = sampleQuestionId();
        String userId = userIds.get(userIds.size() - 1);
        long pendingId = ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE);
        jdbcTemplate.update("insert into comment (id, target_type, target_id, user_id, parent_id, "
                        + "root_id, content, status, correction_status, is_risk, is_deleted) "
                        + "values (?, 1, ?, ?, 0, 0, ?, 0, 0, 0, 0)",
                pendingId, Long.valueOf(questionId), Long.valueOf(userId), "机审待确认的纠错");
        ApiResponse before = client.get(COMMENTS + "?targetType=1&targetId=" + questionId, null);

        ApiResponse approved = client.post("/api/admin/comments/" + pendingId + "/moderate",
                client.adminToken(), client.writeJson(Map.of("action", "approve")));
        ApiResponse after = client.get(COMMENTS + "?targetType=1&targetId=" + questionId, null);

        assertEquals(0, before.body().path("data").path("total").asInt());
        assertEquals(0, approved.body().path("code").asInt());
        assertEquals(1, after.body().path("data").path("total").asInt());
    }

    @Test
    void should_return_my_comments_with_target_title() throws Exception {
        String token = loginBound();
        JsonNode question = sampleQuestion();
        String questionId = question.path("id").asText();
        createCommentId(token, 1, questionId, "我的纠错评论", 1, null);

        ApiResponse mine = client.get("/api/app/me/comments", token);
        JsonNode item = mine.body().path("data").path("records").get(0);

        assertEquals(0, mine.body().path("code").asInt());
        assertEquals(question.path("title").asText(), item.path("targetTitle").asText());
        assertFalse(item.path("targetDeleted").asBoolean());
    }

    private ApiResponse createComment(String token, int targetType, String targetId,
                                      String content, Integer correctionType, String parentId)
            throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("targetType", targetType);
        body.put("targetId", targetId);
        body.put("content", content);
        if (correctionType != null) {
            body.put("correctionType", correctionType);
        }
        if (parentId != null) {
            body.put("parentId", parentId);
        }
        return client.post(COMMENTS, token, client.writeJson(body));
    }

    private String createCommentId(String token, int targetType, String targetId, String content,
                                   Integer correctionType, String parentId) throws Exception {
        ApiResponse response = createComment(token, targetType, targetId, content, correctionType,
                parentId);
        assertEquals(0, response.body().path("code").asInt());
        return response.body().path("data").asText();
    }

    private String publishedExperience(String token) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("company", "某互联网公司");
        body.put("companyAnonymous", false);
        body.put("role", "Java 后端开发");
        body.put("round", "二面");
        body.put("result", 0);
        body.put("content", "评论测试用面经正文。");
        body.put("tagIds", List.of());
        body.put("questionIds", List.of());
        body.put("supplements", List.of());
        String id = client.post("/api/app/experiences", token, client.writeJson(body))
                .body().path("data").asText();
        client.post("/api/admin/experiences/" + id + "/approve", client.adminToken(), "");
        return id;
    }

    private String loginBound() throws Exception {
        String token = loginUnbound();
        String phone = "136" + String.format("%08d",
                ThreadLocalRandom.current().nextInt(100_000_000));
        client.post("/api/app/me/phone/code", token, client.writeJson(Map.of("phone", phone)));
        ApiResponse bind = client.post("/api/app/me/phone", token,
                client.writeJson(Map.of("phone", phone, "code", MOCK_SMS_CODE)));
        assertEquals(0, bind.body().path("code").asInt());
        return token;
    }

    private String loginUnbound() throws Exception {
        ApiResponse response = client.loginApp("test-code-" + UUID.randomUUID());
        userIds.add(response.body().path("data").path("user").path("id").asText());
        return response.body().path("data").path("accessToken").asText();
    }

    private JsonNode sampleQuestion() throws Exception {
        JsonNode records = client.get("/api/app/questions?pageNo=1&pageSize=1", null)
                .body().path("data").path("records");
        assertTrue(records.size() >= 1);
        return records.get(0);
    }

    private String sampleQuestionId() throws Exception {
        return sampleQuestion().path("id").asText();
    }

    private JsonNode findGroup(JsonNode body, String questionId) {
        for (JsonNode node : body.path("data").path("records")) {
            if (questionId.equals(node.path("questionId").asText())) {
                return node;
            }
        }
        return null;
    }
}
