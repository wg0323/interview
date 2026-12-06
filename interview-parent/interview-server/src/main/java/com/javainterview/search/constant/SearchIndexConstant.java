package com.javainterview.search.constant;

/**
 * 搜索索引与别名，查询走别名，写入走具体索引。
 */
public final class SearchIndexConstant {

    public static final String QUESTION_INDEX = "question_v1";
    public static final String QUESTION_ALIAS = "question";
    public static final String EXPERIENCE_INDEX = "experience_v2";
    public static final String EXPERIENCE_ALIAS = "experience";

    private SearchIndexConstant() {
    }
}
