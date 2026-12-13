package com.javainterview.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

/**
 * 接口测试客户端：统一构造请求、计算 Content-Digest、解析 JSON 响应。
 */
class ApiTestClient {

    private static final String AUTHORIZATION = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;

    ApiTestClient(MockMvc mockMvc, ObjectMapper objectMapper) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
    }

    ApiResponse get(String url, String token) throws Exception {
        return execute(request(MockMvcRequestBuilders.get(url), token));
    }

    ApiResponse post(String url, String token, String body) throws Exception {
        return post(url, token, body, newKey());
    }

    ApiResponse post(String url, String token, String body, String idempotencyKey) throws Exception {
        return execute(jsonRequest(MockMvcRequestBuilders.post(url), token, body, idempotencyKey));
    }

    ApiResponse postWithoutKey(String url, String token, String body) throws Exception {
        return execute(request(MockMvcRequestBuilders.post(url), token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
                .header("Content-Digest", digest(body)));
    }

    ApiResponse postWithRawDigest(String url, String token, String body,
                                  String idempotencyKey, String rawDigest) throws Exception {
        return execute(request(MockMvcRequestBuilders.post(url), token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
                .header("Idempotency-Key", idempotencyKey)
                .header("Content-Digest", rawDigest));
    }

    ApiResponse put(String url, String token, String body, String idempotencyKey) throws Exception {
        return execute(jsonRequest(MockMvcRequestBuilders.put(url), token, body, idempotencyKey));
    }

    ApiResponse delete(String url, String token) throws Exception {
        return execute(request(MockMvcRequestBuilders.delete(url), token));
    }

    ApiResponse loginAdmin(String username, String password) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "grantType", "password",
                "username", username,
                "password", password));
        return post("/api/admin/auth/login", null, body);
    }

    ApiResponse loginApp(String code) throws Exception {
        return loginApp(code, "test-device-0001");
    }

    ApiResponse loginApp(String code, String deviceId) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "grantType", "wechat_openid",
                "code", code,
                "deviceId", deviceId));
        return post("/api/app/auth/login", null, body);
    }

    String adminToken() throws Exception {
        ApiResponse response = loginAdmin("admin", "123456");
        return response.body().path("data").path("accessToken").asText();
    }

    String appToken() throws Exception {
        ApiResponse response = loginApp("test-code-" + UUID.randomUUID());
        return response.body().path("data").path("accessToken").asText();
    }

    String writeJson(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }

    private MockHttpServletRequestBuilder jsonRequest(MockHttpServletRequestBuilder builder,
                                                      String token, String body,
                                                      String idempotencyKey) {
        return request(builder, token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
                .header("Idempotency-Key", idempotencyKey)
                .header("Content-Digest", digest(body));
    }

    private MockHttpServletRequestBuilder request(MockHttpServletRequestBuilder builder,
                                                  String token) {
        if (token != null && !token.isEmpty()) {
            builder.header(AUTHORIZATION, BEARER_PREFIX + token);
        }
        return builder;
    }

    private ApiResponse execute(MockHttpServletRequestBuilder builder) throws Exception {
        MvcResult result = mockMvc.perform(builder).andReturn();
        String content = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        JsonNode body = content.isEmpty() ? objectMapper.nullNode() : objectMapper.readTree(content);
        return new ApiResponse(result.getResponse().getStatus(), body);
    }

    private String newKey() {
        return "test-" + UUID.randomUUID();
    }

    private String digest(String body) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(body.getBytes(StandardCharsets.UTF_8));
            return "sha-256=:" + Base64.getEncoder().encodeToString(hash) + ":";
        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }
    }

    record ApiResponse(int status, JsonNode body) {
    }
}
