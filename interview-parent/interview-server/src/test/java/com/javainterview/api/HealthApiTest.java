package com.javainterview.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.javainterview.api.ApiTestClient.ApiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 健康检查：无需登录，数据库可用时返回 UP。
 */
@SpringBootTest(properties = "wechat.mock-enabled=true")
@AutoConfigureMockMvc
class HealthApiTest {

    private final ApiTestClient client;

    @Autowired
    HealthApiTest(MockMvc mockMvc, ObjectMapper objectMapper) {
        this.client = new ApiTestClient(mockMvc, objectMapper);
    }

    @Test
    void should_return_up_when_health() throws Exception {
        ApiResponse response = client.get("/api/health", null);

        assertEquals(0, response.body().path("code").asInt());
        assertEquals("UP", response.body().path("data").path("status").asText());
    }
}
