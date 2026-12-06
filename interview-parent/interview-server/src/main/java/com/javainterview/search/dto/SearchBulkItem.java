package com.javainterview.search.dto;

import java.util.Map;

/**
 * 批量索引的一条操作：upsert 或 delete。
 */
public record SearchBulkItem(String id, Map<String, Object> document, boolean delete) {

    public static SearchBulkItem upsert(String id, Map<String, Object> document) {
        return new SearchBulkItem(id, document, false);
    }

    public static SearchBulkItem delete(String id) {
        return new SearchBulkItem(id, Map.of(), true);
    }
}
