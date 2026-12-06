package com.javainterview.search.dto;

import java.util.List;
import java.util.Map;

/**
 * 单条 ES 命中结果。
 */
public record SearchHit(String id, Map<String, Object> source, Map<String, List<String>> highlight) {
}
