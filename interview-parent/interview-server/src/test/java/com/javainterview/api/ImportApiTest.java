package com.javainterview.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.annotation.Transactional;

/**
 * 后台导入：预览不写库、提交幂等、本地图片引用拒绝。
 */
@SpringBootTest(properties = "wechat.mock-enabled=true")
@AutoConfigureMockMvc
@Transactional
class ImportApiTest {

    private static final String FILE_NAME = "Java 基础面试题_e2e.md";

    private static final String MARKDOWN = """
            # Java 基础面试题

            ## 1. 联调导入题目A

            - 难度：简单
            - 标签：Java基础
            - 链接：https://www.mianshiya.com/question/900000001

            ### 答案
            这是联调导入答案。
            """;

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;
    private final ApiTestClient client;
    private final JdbcTemplate jdbcTemplate;

    @Autowired
    ImportApiTest(MockMvc mockMvc, ObjectMapper objectMapper, JdbcTemplate jdbcTemplate) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
        this.jdbcTemplate = jdbcTemplate;
        this.client = new ApiTestClient(mockMvc, objectMapper);
    }

    @Test
    void should_preview_without_writing_database() throws Exception {
        JsonNode body = upload("/api/admin/imports/preview", FILE_NAME, MARKDOWN);

        assertEquals(0, body.path("code").asInt());
        assertEquals(1, body.path("data").path("total").asInt());
        assertEquals(0, body.path("data").path("existingCount").asInt());
        assertEquals(0, body.path("data").path("relativeImageCount").asInt());
        assertEquals(true, body.path("data").path("categoryExists").asBoolean());
        assertEquals(0, importedCount());
    }

    @Test
    void should_import_idempotently() throws Exception {
        JsonNode first = upload("/api/admin/imports/commit", FILE_NAME, MARKDOWN);
        assertEquals(0, first.path("code").asInt());
        assertEquals(1, first.path("data").path("success").asInt());
        assertEquals(1, importedCount());
        assertEquals(1, importedStatus());

        JsonNode second = upload("/api/admin/imports/commit", FILE_NAME, MARKDOWN);
        assertEquals(1, second.path("data").path("success").asInt());
        assertEquals(1, importedCount());
    }

    @Test
    void should_reject_when_answer_has_local_image() throws Exception {
        String markdown = MARKDOWN.replace("这是联调导入答案。",
                "这是联调导入答案。\n\n![示意图](images/900000001/a.png)");

        JsonNode preview = upload("/api/admin/imports/preview", FILE_NAME, markdown);
        assertEquals(1, preview.path("data").path("relativeImageCount").asInt());

        JsonNode commit = upload("/api/admin/imports/commit", FILE_NAME, markdown);
        assertEquals(40000, commit.path("code").asInt());
    }

    private int importedCount() {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM question WHERE source_question_id = ?",
                Integer.class, "900000001");
        return count == null ? 0 : count;
    }

    private int importedStatus() {
        return jdbcTemplate.queryForObject(
                "SELECT status FROM question WHERE source_question_id = ?",
                Integer.class, "900000001");
    }

    private JsonNode upload(String path, String fileName, String content) throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", fileName, "text/markdown",
                content.getBytes(StandardCharsets.UTF_8));
        String response = mockMvc.perform(MockMvcRequestBuilders.multipart(path)
                        .file(file)
                        .header("Authorization", "Bearer " + client.adminToken()))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response);
    }
}
