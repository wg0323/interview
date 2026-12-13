package com.javainterview.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.javainterview.api.ApiTestClient.ApiResponse;
import com.javainterview.common.constant.RedisKeyConstant;
import java.util.ArrayList;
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
 * 我的页面：手机号绑定/换绑、昵称、注销与鉴权。
 */
@SpringBootTest(properties = "wechat.mock-enabled=true")
@AutoConfigureMockMvc
@Transactional
class AppMeApiTest {

    private static final String MOCK_SMS_CODE = "123456";

    private final ApiTestClient client;
    private final RedissonClient redissonClient;
    private final List<String> userIds = new ArrayList<>();

    @Autowired
    AppMeApiTest(MockMvc mockMvc, ObjectMapper objectMapper, RedissonClient redissonClient) {
        this.client = new ApiTestClient(mockMvc, objectMapper);
        this.redissonClient = redissonClient;
    }

    @AfterEach
    void cleanSmsKeys() {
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
    void should_return_unbound_profile_when_user_logs_in() throws Exception {
        String token = login();

        ApiResponse response = client.get("/api/app/me", token);

        assertEquals(0, response.body().path("code").asInt());
        assertFalse(response.body().path("data").path("phoneBound").asBoolean());
        assertTrue(response.body().path("data").path("nickname").asText().length() > 0);
    }

    @Test
    void should_return_401_when_me_accessed_without_token() throws Exception {
        ApiResponse response = client.get("/api/app/me", null);

        assertEquals(401, response.status());
    }

    @Test
    void should_bind_phone_when_sms_code_valid() throws Exception {
        String token = login();
        String phone = randomPhone();

        assertEquals(0, client.post("/api/app/me/phone/code", token,
                client.writeJson(Map.of("phone", phone))).body().path("code").asInt());
        ApiResponse response = client.post("/api/app/me/phone", token,
                client.writeJson(Map.of("phone", phone, "code", MOCK_SMS_CODE)));

        assertEquals(0, response.body().path("code").asInt());
        assertTrue(response.body().path("data").path("phoneBound").asBoolean());
        assertEquals(phone.substring(7), response.body().path("data").path("phoneLast4").asText());
    }

    @Test
    void should_reject_when_sms_code_invalid() throws Exception {
        String token = login();
        String phone = randomPhone();
        client.post("/api/app/me/phone/code", token, client.writeJson(Map.of("phone", phone)));

        ApiResponse response = client.post("/api/app/me/phone", token,
                client.writeJson(Map.of("phone", phone, "code", "000000")));

        assertEquals(40003, response.body().path("code").asInt());
    }

    @Test
    void should_reject_when_phone_bound_by_other_user() throws Exception {
        String phone = randomPhone();
        String firstToken = login();
        client.post("/api/app/me/phone/code", firstToken, client.writeJson(Map.of("phone", phone)));
        assertEquals(0, client.post("/api/app/me/phone", firstToken,
                client.writeJson(Map.of("phone", phone, "code", MOCK_SMS_CODE)))
                .body().path("code").asInt());

        String secondToken = login();
        client.post("/api/app/me/phone/code", secondToken, client.writeJson(Map.of("phone", phone)));
        ApiResponse response = client.post("/api/app/me/phone", secondToken,
                client.writeJson(Map.of("phone", phone, "code", MOCK_SMS_CODE)));

        assertEquals(40902, response.body().path("code").asInt());
    }

    @Test
    void should_update_nickname_when_valid() throws Exception {
        String token = login();

        ApiResponse response = client.put("/api/app/me", token,
                client.writeJson(Map.of("nickname", "想进大厂的阿伟")), "nick-" + UUID.randomUUID());

        assertEquals(0, response.body().path("code").asInt());
        assertEquals("想进大厂的阿伟", response.body().path("data").path("nickname").asText());
    }

    @Test
    void should_reject_when_nickname_too_short() throws Exception {
        String token = login();

        ApiResponse response = client.put("/api/app/me", token,
                client.writeJson(Map.of("nickname", "a")), "nick-" + UUID.randomUUID());

        assertEquals(40000, response.body().path("code").asInt());
    }

    @Test
    void should_deactivate_and_revoke_session_when_user_requests() throws Exception {
        ApiResponse login = client.loginApp("deactivate-" + UUID.randomUUID());
        String token = login.body().path("data").path("accessToken").asText();
        String refreshToken = login.body().path("data").path("refreshToken").asText();
        userIds.add(login.body().path("data").path("user").path("id").asText());

        ApiResponse response = client.delete("/api/app/me", token);

        assertEquals(0, response.body().path("code").asInt());
        // 会话被撤销：refresh 不可再用（access 的版本失效在提交后生效，测试事务内不可观测）
        ApiResponse refresh = client.post("/api/app/auth/refresh", null,
                client.writeJson(Map.of("refreshToken", refreshToken,
                        "deviceId", "test-device-0001")));
        assertEquals(401, refresh.status());
        assertEquals(40107, refresh.body().path("code").asInt());
    }

    @Test
    void should_create_new_account_when_login_after_deactivate() throws Exception {
        ApiResponse firstLogin = client.loginApp("deactivate-" + UUID.randomUUID());
        String firstUserId = firstLogin.body().path("data").path("user").path("id").asText();
        userIds.add(firstUserId);
        client.delete("/api/app/me", firstLogin.body().path("data").path("accessToken").asText());

        // wx.login 每次给新 code，已注销的账号不会被复用
        ApiResponse secondLogin = client.loginApp("deactivate-" + UUID.randomUUID());
        String secondUserId = secondLogin.body().path("data").path("user").path("id").asText();
        userIds.add(secondUserId);

        assertEquals(0, secondLogin.body().path("code").asInt());
        assertNotEquals(firstUserId, secondUserId);
        ApiResponse secondProfile = client.get("/api/app/me",
                secondLogin.body().path("data").path("accessToken").asText());
        assertFalse(secondProfile.body().path("data").path("phoneBound").asBoolean());
    }

    private String login() throws Exception {
        ApiResponse response = client.loginApp("test-code-" + UUID.randomUUID());
        userIds.add(response.body().path("data").path("user").path("id").asText());
        return response.body().path("data").path("accessToken").asText();
    }

    private String randomPhone() {
        return "139" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
    }
}
