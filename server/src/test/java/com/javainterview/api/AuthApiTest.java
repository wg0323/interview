package com.javainterview.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.javainterview.api.ApiTestClient.ApiResponse;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * 双入口登录与访问控制。
 */
@SpringBootTest(properties = "wechat.mock-enabled=true")
@AutoConfigureMockMvc
@Transactional
class AuthApiTest {

    private final ApiTestClient client;

    @Autowired
    AuthApiTest(MockMvc mockMvc, ObjectMapper objectMapper) {
        this.client = new ApiTestClient(mockMvc, objectMapper);
    }

    @Test
    void should_login_and_return_token_when_admin_credentials_valid() throws Exception {
        ApiResponse response = client.loginAdmin("admin", "123456");

        assertEquals(200, response.status());
        assertEquals(0, response.body().path("code").asInt());
        assertFalse(response.body().path("data").path("accessToken").asText().isEmpty());
        assertEquals(12 * 60 * 60, response.body().path("data").path("expiresIn").asInt());
        assertEquals("admin", response.body().path("data").path("admin").path("username").asText());
    }

    @Test
    void should_reject_login_when_password_invalid() throws Exception {
        ApiResponse response = client.loginAdmin("admin", "wrong-password-" + UUID.randomUUID());

        assertEquals(200, response.status());
        assertEquals(40100, response.body().path("code").asInt());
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
        assertEquals(40300, response.body().path("code").asInt());
    }

    @Test
    void should_create_user_and_issue_token_when_app_login_with_mock_code() throws Exception {
        ApiResponse response = client.loginApp("test-code-" + UUID.randomUUID());

        assertEquals(200, response.status());
        assertEquals(0, response.body().path("code").asInt());
        assertFalse(response.body().path("data").path("accessToken").asText().isEmpty());
        assertEquals(7 * 24 * 60 * 60, response.body().path("data").path("expiresIn").asInt());
        assertTrue(response.body().path("data").path("user").path("nickname").asText()
                .startsWith("用户"));
        assertFalse(response.body().path("data").path("user").path("phoneBound").asBoolean());
    }

    @Test
    void should_allow_public_browse_when_token_invalid() throws Exception {
        ApiResponse response = client.get("/api/app/categories?scope=home", "invalid.token.value");

        assertEquals(200, response.status());
        assertEquals(0, response.body().path("code").asInt());
    }

    @Test
    void should_return_401_when_admin_api_accessed_with_invalid_token() throws Exception {
        ApiResponse response = client.get("/api/admin/categories", "invalid.token.value");

        assertEquals(401, response.status());
        assertEquals(40100, response.body().path("code").asInt());
    }

    @Test
    void should_revoke_token_when_logout_called() throws Exception {
        String token = client.appToken();

        ApiResponse logout = client.post("/api/app/auth/logout", token, "");
        assertEquals(200, logout.status());
        assertEquals(0, logout.body().path("code").asInt());

        ApiResponse afterLogout = client.post("/api/app/auth/logout", token, "");
        assertEquals(401, afterLogout.status());
        assertEquals(40100, afterLogout.body().path("code").asInt());
    }
}
