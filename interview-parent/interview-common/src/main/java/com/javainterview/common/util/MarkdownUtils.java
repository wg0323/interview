package com.javainterview.common.util;

/**
 * Markdown 文本工具，答案摘要规则需与题库导入保持一致。
 */
public final class MarkdownUtils {

    private static final String ANSWER_KEY_SECTION = "### 回答重点";
    private static final String SECTION_PREFIX = "\n### ";
    private static final int MAX_TEXT_LENGTH = 4000;

    private MarkdownUtils() {
    }

    /**
     * 提取「回答重点」的纯文本，剥离代码块、表格、图片与标记符号，供全文索引与摘要使用。
     */
    public static String extractAnswerText(String answerMd) {
        if (answerMd == null || answerMd.isBlank()) {
            return "";
        }
        String section = answerMd;
        int start = answerMd.indexOf(ANSWER_KEY_SECTION);
        if (start >= 0) {
            section = answerMd.substring(start + ANSWER_KEY_SECTION.length());
        }
        int next = section.indexOf(SECTION_PREFIX);
        if (next >= 0) {
            section = section.substring(0, next);
        }
        String plain = section
                .replaceAll("(?s)```.*?```", " ")
                .replaceAll("!\\[[^\\]]*\\]\\([^)]*\\)", " ")
                .replaceAll("\\[([^\\]]+)\\]\\([^)]*\\)", "$1")
                .replaceAll("(?m)^\\s*\\|.*$", " ")
                .replaceAll("(?m)^\\s*#+\\s*", " ")
                .replaceAll("(?m)^\\s*>\\s?", " ")
                .replaceAll("(?m)^\\s*[*-]\\s+", " ")
                .replaceAll("[*_`~]", "")
                .replaceAll("<[^>]+>", " ")
                .replaceAll("\\s+", " ")
                .trim();
        return plain.length() > MAX_TEXT_LENGTH ? plain.substring(0, MAX_TEXT_LENGTH) : plain;
    }
}
