package com.javainterview.framework.security.idempotent;

/**
 * 幂等键状态判定结果。
 */
public enum IdempotencyState {

    FIRST_TIME,
    DUPLICATE,
    CONFLICT,
    PAYLOAD_MISMATCH,
    RESULT_TOO_LARGE
}
