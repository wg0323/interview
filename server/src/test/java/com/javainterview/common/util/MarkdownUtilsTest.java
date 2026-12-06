package com.javainterview.common.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MarkdownUtilsTest {

    @Test
    void should_extract_key_section_without_markup_when_answer_contains_code_and_table() {
        String answer = """
                ### 回答重点
                这是**重点**内容，包含 `行内代码`。
                ```java
                System.out.println("code");
                ```
                | 列1 | 列2 |
                | --- | --- |
                | a   | b   |
                ### 扩展知识
                扩展内容不应出现在摘要里
                """;

        String text = MarkdownUtils.extractAnswerText(answer);

        assertTrue(text.startsWith("这是重点内容，包含 行内代码"));
        assertFalse(text.contains("System.out"));
        assertFalse(text.contains("扩展内容"));
        assertFalse(text.contains("|"));
    }

    @Test
    void should_cut_to_4000_chars_when_answer_too_long() {
        String answer = "### 回答重点\n" + "a".repeat(5000);

        String text = MarkdownUtils.extractAnswerText(answer);

        assertEquals(4000, text.length());
    }

    @Test
    void should_return_empty_when_answer_blank() {
        assertEquals("", MarkdownUtils.extractAnswerText(null));
        assertEquals("", MarkdownUtils.extractAnswerText("  "));
    }
}
