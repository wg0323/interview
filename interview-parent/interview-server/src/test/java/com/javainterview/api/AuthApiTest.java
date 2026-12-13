package com.javainterview.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.javainterview.api.ApiTestClient.ApiResponse;
import com.javainterview.common.util.DigestUtils;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * 双入口登录与访问控制（auth-starter 1.1.0：admin cookie、app body）。
 */
@SpringBootTest(properties = "wechat.mock-enabled=true")
@AutoConfigureMockMvc
@Transactional
class AuthApiTest {

    private final ApiTestClient client;
    private final JdbcTemplate jdbcTemplate;

    @Autowired
    AuthApiTest(MockMvc mockMvc, ObjectMapper objectMapper, JdbcTemplate jdbcTemplate) {
        this.client = new ApiTestClient(mockMvc, objectMapper);
        this.jdbcTemplate = jdbcTemplate;
    }

    @Test
    void should_login_and_return_token_when_admin_credentials_valid() throws Exception {
        ApiResponse response = client.loginAdmin("admin", "123456");

        assertEquals(200, response.status());
        assertEquals(0, response.body().path("code").asInt());
        assertFalse(response.body().path("data").path("accessToken").asText().isEmpty());
        assertEquals(30 * 60, response.body().path("data").path("expiresIn").asInt());
        assertEquals("admin", response.body().path("data").path("user").path("displayName").asText());
        assertEquals("admin", response.body().path("data").path("user").path("clientId").asText());
        // cookie 模式不返回 refreshToken，只写 HttpOnly Cookie
        assertTrue(response.body().path("data").path("refreshToken").isNull()
                || response.body().path("data").path("refreshToken").isMissingNode());
    }

    @Test
    void should_reject_login_when_password_invalid() throws Exception {
        ApiResponse response = client.loginAdmin("admin", "wrong-password-" + UUID.randomUUID());

        assertEquals(401, response.status());
        assertEquals(40104, response.body().path("code").asInt());
    }

    @Test
    void should_return_401_when_admin_api_accessed_without_token() throws Exception {
        ApiResponse response = client.get("/api/admin/categories", null);

        assertEquals(401, response.status());
        assertEquals(40100, response.body().path("code").asInt());
    }

    @Test
    void should_return_403_when_app_token_used_on_admin_api() throws Exception {
        String appToken = client.appToken();

        ApiResponse response = client.get("/api/admin/categories", appToken);

        assertEquals(403, response.status());
        assertEquals(40301, response.body().path("code").asInt());
    }

    @Test
    void should_create_user_and_issue_token_when_app_login_with_mock_code() throws Exception {
        ApiResponse response = client.loginApp("test-code-" + UUID.randomUUID());

        assertEquals(200, response.status());
        assertEquals(0, response.body().path("code").asInt());
        assertFalse(response.body().path("data").path("accessToken").asText().isEmpty());
        assertFalse(response.body().path("data").path("refreshToken").asText().isEmpty());
        assertEquals(30 * 60, response.body().path("data").path("expiresIn").asInt());
        assertEquals("app", response.body().path("data").path("user").path("clientId").asText());
        assertFalse(response.body().path("data").path("user").path("id").asText().isEmpty());
    }

    @Test
    void should_reject_public_read_when_token_invalid() throws Exception {
        ApiResponse response = client.get("/api/app/categories?scope=home", "invalid.token.value");

        assertEquals(401, response.status());
        assertEquals(40102, response.body().path("code").asInt());
    }

    @Test
    void should_return_401_when_admin_api_accessed_with_invalid_token() throws Exception {
        ApiResponse response = client.get("/api/admin/categories", "invalid.token.value");

        assertEquals(401, response.status());
        assertEquals(40102, response.body().path("code").asInt());
    }

    @Test
    void should_rotate_refresh_token_and_reject_replayed_one() throws Exception {
        String deviceId = "test-device-" + UUID.randomUUID().toString().substring(0, 8);
        ApiResponse login = client.loginApp("refresh-" + UUID.randomUUID(), deviceId);
        String refreshToken = login.body().path("data").path("refreshToken").asText();

        ApiResponse refreshed = client.post("/api/app/auth/refresh", null,
                client.writeJson(Map.of("refreshToken", refreshToken, "deviceId", deviceId)));
        assertEquals(200, refreshed.status());
        assertFalse(refreshed.body().path("data").path("accessToken").asText().isEmpty());
        assertFalse(refreshed.body().path("data").path("refreshToken").asText().isEmpty());

        // 宽限期（30s）内重放旧 refresh 按并发刷新处理，返回 409/40109；超出宽限期才是 40107
        ApiResponse replay = client.post("/api/app/auth/refresh", null,
                client.writeJson(Map.of("refreshToken", refreshToken, "deviceId", deviceId)));
        assertEquals(409, replay.status());
        assertEquals(40109, replay.body().path("code").asInt());
    }

    @Test
    void should_reject_login_when_account_banned() throws Exception {
        String code = "banned-" + UUID.randomUUID();
        String openid = "mock_" + DigestUtils.sha256Hex(code).substring(0, 24);
        jdbcTemplate.update("insert into app_user (id, openid, nickname, avatar_url, status, "
                        + "is_deleted) values (?, ?, ?, '', 2, 0)",
                ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE), openid, "封禁用户");

        ApiResponse response = client.loginApp(code);

        assertEquals(401, response.status());
        assertEquals(40105, response.body().path("code").asInt());
    }

    @Test
    void should_revoke_session_when_logout_called() throws Exception {
        String deviceId = "test-device-" + UUID.randomUUID().toString().substring(0, 8);
        ApiResponse login = client.loginApp("logout-" + UUID.randomUUID(), deviceId);
        String token = login.body().path("data").path("accessToken").asText();
        String refreshToken = login.body().path("data").path("refreshToken").asText();

        ApiResponse logout = client.post("/api/app/auth/logout", token, "{}");
        assertEquals(200, logout.status());
        assertEquals(0, logout.body().path("code").asInt());

        ApiResponse refresh = client.post("/api/app/auth/refresh", null,
                client.writeJson(Map.of("refreshToken", refreshToken, "deviceId", deviceId)));
        assertEquals(401, refresh.status());
        assertEquals(40107, refresh.body().path("code").asInt());
    }
}
