package com.javainterview.framework.security.idempotent;

/**
 * 幂等请求头约定，客户端与服务端共用同一份常量。
 */
public final class IdempotencyHeaders {

    public static final String KEY = "Idempotency-Key";
    public static final String DIGEST = "Content-Digest";

    public static final String KEY_DESCRIPTION =
            "幂等键，8~128 位 [A-Za-z0-9_-]，同一操作重试必须复用";
    public static final String DIGEST_DESCRIPTION =
            "请求体摘要 sha-256=:<base64>:，由客户端按实际 body 计算";

    private IdempotencyHeaders() {
    }
}
