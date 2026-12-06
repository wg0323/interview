package com.javainterview.search.dto;

import java.util.List;

/**
 * ES 查询页结果。
 */
public record SearchPage(long total, List<SearchHit> hits) {
}
