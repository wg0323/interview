package com.javainterview.search.constant;

/**
 * search_outbox 取值：聚合类型与操作。
 */
public final class SearchOutboxConstant {

    public static final int AGGREGATE_QUESTION = 1;
    public static final int AGGREGATE_EXPERIENCE = 2;
    public static final int OPERATION_UPSERT = 1;
    public static final int OPERATION_DELETE = 2;
    public static final int STATUS_PENDING = 0;
    public static final int STATUS_DONE = 1;
    public static final int STATUS_FAILED = 2;
    public static final int INITIAL_RETRY_COUNT = 0;

    private SearchOutboxConstant() {
    }
}
