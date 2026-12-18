package com.javainterview.search.constant;

/**
 * outbox_event 取值：聚合类型与操作。
 */
public final class SearchOutboxConstant {

    public static final int AGGREGATE_QUESTION = 1;
    public static final int AGGREGATE_EXPERIENCE = 2;
    public static final int OPERATION_UPSERT = 1;
    public static final int OPERATION_DELETE = 2;

    private SearchOutboxConstant() {
    }
}
