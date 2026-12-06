package com.javainterview.search.util;

/**
 * ES 高亮片段转义：只保留内部标记，其余 HTML 一律转义。
 */
public final class HighlightSanitizer {

    public static final String MARK_START = "[[H]]";
    public static final String MARK_END = "[[/H]]";

    private HighlightSanitizer() {
    }

    public static String sanitize(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        return escape(raw)
                .replace(MARK_START, "<mark>")
                .replace(MARK_END, "</mark>");
    }

    public static String plain(String raw) {
        return raw == null ? "" : escape(raw);
    }

    public static String firstChars(String raw, int maxLength) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        String normalized = raw.replaceAll("\\s+", " ").trim();
        if (normalized.length() <= maxLength) {
            return normalized;
        }
        return normalized.substring(0, maxLength) + "…";
    }

    private static String escape(String value) {
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
