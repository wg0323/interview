package com.javainterview.search.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * 高亮片段只保留 mark 标记，其余 HTML 必须转义。
 */
class HighlightSanitizerTest {

    @Test
    void should_escape_html_when_plain_text() {
        assertEquals("&lt;script&gt;alert(1)&lt;/script&gt;",
                HighlightSanitizer.plain("<script>alert(1)</script>"));
    }

    @Test
    void should_keep_mark_when_sanitizing_highlight() {
        assertEquals("&lt;b&gt;<mark>线程池</mark>&lt;/b&gt;",
                HighlightSanitizer.sanitize("<b>[[H]]线程池[[/H]]</b>"));
    }

    @Test
    void should_truncate_when_text_too_long() {
        assertEquals("abcd…", HighlightSanitizer.firstChars("abcd efgh", 4));
    }
}
