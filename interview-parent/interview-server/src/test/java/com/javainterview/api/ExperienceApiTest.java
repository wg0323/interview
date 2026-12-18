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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * 面经接口：先审后发、匿名展示、审核流转、点赞与删除。
 */
@SpringBootTest(properties = "wechat.mock-enabled=true")
@AutoConfigureMockMvc
@Transactional
class ExperienceApiTest {

    private static final String EXPERIENCES = "/api/app/experiences";
    private static final String MOCK_SMS_CODE = "123456";

    private final ApiTestClient client;
    private final RedissonClient redissonClient;
    private final JdbcTemplate jdbcTemplate;
    private final List<String> userIds = new ArrayList<>();

    @Autowired
    ExperienceApiTest(MockMvc mockMvc, ObjectMapper objectMapper, RedissonClient redissonClient,
                      JdbcTemplate jdbcTemplate) {
        this.client = new ApiTestClient(mockMvc, objectMapper);
        this.redissonClient = redissonClient;
        this.jdbcTemplate = jdbcTemplate;
    }

    @AfterEach
    void cleanRedisKeys() {
        for (String userId : userIds) {
            redissonClient.getBucket(RedisKeyConstant.SMS_PHONE_CODE + userId,
                    org.redisson.client.codec.StringCodec.INSTANCE).delete();
            redissonClient.getAtomicLong(RedisKeyConstant.SMS_PHONE_FAIL + userId).delete();
            redissonClient.getRateLimiter(
                    RedisKeyConstant.RATE_LIMIT + "sms:phone:" + userId).delete();
            redissonClient.getRateLimiter(
                    RedisKeyConstant.RATE_LIMIT + "sms:phone:daily:" + userId).delete();
        }
    }

    @Test
    void should_reject_when_publish_without_phone() throws Exception {
        String token = loginUnbound();

        ApiResponse response = client.post(EXPERIENCES, token,
                client.writeJson(form(false, false)));

        assertEquals(40300, response.body().path("code").asInt());
    }

    @Test
    void should_hide_pending_when_published() throws Exception {
        String token = loginBound();
        String id = create(token, false);

        ApiResponse list = client.get(EXPERIENCES + "?pageNo=1&pageSize=50", null);
        ApiResponse detail = client.get(EXPERIENCES + "/" + id, null);
        ApiResponse mine = client.get("/api/app/me/experiences", token);

        assertFalse(listContains(list.body(), id));
        assertEquals(40400, detail.body().path("code").asInt());
        assertEquals(0, myItem(mine.body(), id).path("status").asInt());
    }

    @Test
    void should_show_after_approve() throws Exception {
        String token = loginBound();
        String id = create(token, false);

        approve(id);

        ApiResponse list = client.get(EXPERIENCES + "?pageNo=1&pageSize=50", null);
        ApiResponse detail = client.get(EXPERIENCES + "/" + id, null);
        assertTrue(listContains(list.body(), id));
        assertEquals(0, detail.body().path("code").asInt());
        assertEquals(2, detail.body().path("data").path("questions").size());
        assertEquals(1, detail.body().path("data").path("tags").size());
        assertFalse(detail.body().path("data").path("authorName").asText().isEmpty());
    }

    @Test
    void should_mask_company_when_anonymous() throws Exception {
        String token = loginBound();
        String id = create(token, true);
        approve(id);

        ApiResponse list = client.get(EXPERIENCES + "?pageNo=1&pageSize=50", null);
        ApiResponse adminDetail = client.get("/api/admin/experiences/" + id,
                client.adminToken());

        assertEquals("匿名", listItem(list.body(), id).path("company").asText());
        assertEquals("某秘密公司", adminDetail.body().path("data").path("company").asText());
        assertTrue(adminDetail.body().path("data").path("companyAnonymous").asBoolean());
    }

    @Test
    void should_return_reason_when_rejected() throws Exception {
        String token = loginBound();
        String id = create(token, false);

        client.post("/api/admin/experiences/" + id + "/reject", client.adminToken(),
                client.writeJson(Map.of("reason", "正文包含公司机密信息")));

        ApiResponse mine = client.get("/api/app/me/experiences", token);
        JsonNode item = myItem(mine.body(), id);
        assertEquals(2, item.path("status").asInt());
        assertEquals("正文包含公司机密信息", item.path("rejectReason").asText());
    }

    @Test
    void should_reject_when_like_own_experience() throws Exception {
        String token = loginBound();
        String id = create(token, false);
        approve(id);

        ApiResponse response = client.post(EXPERIENCES + "/" + id + "/like", token, "");

        assertEquals(40000, response.body().path("code").asInt());
    }

    @Test
    void should_count_once_when_like_twice() throws Exception {
        String ownerToken = loginBound();
        String id = create(ownerToken, false);
        approve(id);
        String otherToken = loginBound();

        ApiResponse first = client.post(EXPERIENCES + "/" + id + "/like", otherToken, "");
        ApiResponse second = client.post(EXPERIENCES + "/" + id + "/like", otherToken, "");
        ApiResponse cancel = client.delete(EXPERIENCES + "/" + id + "/like", otherToken);

        assertEquals(1, first.body().path("data").path("likeCount").asInt());
        assertTrue(first.body().path("data").path("liked").asBoolean());
        assertEquals(1, second.body().path("data").path("likeCount").asInt());
        assertEquals(0, cancel.body().path("data").path("likeCount").asInt());
        assertFalse(cancel.body().path("data").path("liked").asBoolean());
    }

    @Test
    void should_remove_from_list_when_deleted() throws Exception {
        String token = loginBound();
        String id = create(token, false);
        approve(id);

        ApiResponse deleted = client.delete(EXPERIENCES + "/" + id, token);
        ApiResponse list = client.get(EXPERIENCES + "?pageNo=1&pageSize=50", null);
        ApiResponse detail = client.get(EXPERIENCES + "/" + id, null);

        assertEquals(0, deleted.body().path("code").asInt());
        assertFalse(listContains(list.body(), id));
        assertEquals(40400, detail.body().path("code").asInt());
    }

    @Test
    void should_reset_pending_when_edit_rejected() throws Exception {
        String token = loginBound();
        String id = create(token, false);
        client.post("/api/admin/experiences/" + id + "/reject", client.adminToken(),
                client.writeJson(Map.of("reason", "信息不完整")));

        ApiResponse updated = client.put(EXPERIENCES + "/" + id, token,
                client.writeJson(form(false, true)), "exp-edit-" + UUID.randomUUID());
        ApiResponse mine = client.get("/api/app/me/experiences", token);

        assertEquals(0, updated.body().path("code").asInt());
        assertEquals(0, myItem(mine.body(), id).path("status").asInt());
    }

    @Test
    void should_reject_edit_when_published() throws Exception {
        String token = loginBound();
        String id = create(token, false);
        approve(id);

        ApiResponse response = client.put(EXPERIENCES + "/" + id, token,
                client.writeJson(form(false, true)), "exp-edit-" + UUID.randomUUID());

        assertEquals(40000, response.body().path("code").asInt());
    }

    @Test
    void should_write_outbox_when_approved() throws Exception {
        String token = loginBound();
        String id = create(token, false);
        approve(id);

        Integer count = jdbcTemplate.queryForObject(
                "select count(*) from outbox_event where aggregate_type = '2' and aggregate_id = ?",
                Integer.class, Long.valueOf(id));

        assertNotNull(count);
        assertTrue(count >= 1);
    }

    @Test
    void should_page_by_tag_when_hot_sort() throws Exception {
        String token = loginBound();
        String id = create(token, false);
        approve(id);
        String tagId = sampleTagId();

        ApiResponse response = client.get(EXPERIENCES + "?sort=hot&tagId=" + tagId
                + "&pageNo=1&pageSize=10", null);

        assertEquals(0, response.body().path("code").asInt());
        assertTrue(response.body().path("data").path("total").asInt() >= 1);
    }

    private String create(String token, boolean anonymous) throws Exception {
        ApiResponse response = client.post(EXPERIENCES, token,
                client.writeJson(form(anonymous, false)));
        assertEquals(0, response.body().path("code").asInt());
        return response.body().path("data").asText();
    }

    private Map<String, Object> form(boolean anonymous, boolean edited) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("company", anonymous ? "某秘密公司" : "某互联网公司");
        body.put("companyAnonymous", anonymous);
        body.put("role", "Java 后端开发");
        body.put("interviewDate", "2026-11-20");
        body.put("round", "二面");
        body.put("result", 1);
        body.put("content", edited
                ? "补充后的面经正文，描述了完整的两轮面试过程。"
                : "一面问了 HashMap 扩容和线程池参数，二面聊了项目。");
        body.put("tagIds", List.of(sampleTagId()));
        body.put("questionIds", List.of(sampleQuestionId()));
        body.put("supplements", List.of(Map.of("title", "如何排查 Full GC 频繁？")));
        return body;
    }

    private void approve(String id) throws Exception {
        ApiResponse response = client.post("/api/admin/experiences/" + id + "/approve",
                client.adminToken(), "");
        assertEquals(0, response.body().path("code").asInt());
    }

    private String loginBound() throws Exception {
        String token = loginUnbound();
        String phone = "137" + String.format("%08d",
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

    private String sampleTagId() throws Exception {
        JsonNode tags = client.get("/api/app/tags", null).body().path("data");
        assertTrue(tags.size() >= 1);
        return tags.get(0).path("id").asText();
    }

    private String sampleQuestionId() throws Exception {
        JsonNode records = client.get("/api/app/questions?pageNo=1&pageSize=1", null)
                .body().path("data").path("records");
        assertTrue(records.size() >= 1);
        return records.get(0).path("id").asText();
    }

    private boolean listContains(JsonNode body, String id) {
        return listItem(body, id) != null;
    }

    private JsonNode listItem(JsonNode body, String id) {
        for (JsonNode node : body.path("data").path("records")) {
            if (id.equals(node.path("id").asText())) {
                return node;
            }
        }
        return null;
    }

    private JsonNode myItem(JsonNode body, String id) {
        for (JsonNode node : body.path("data").path("records")) {
            if (id.equals(node.path("id").asText())) {
                return node;
            }
        }
        throw new AssertionError("我的面经中未找到 " + id);
    }
}
