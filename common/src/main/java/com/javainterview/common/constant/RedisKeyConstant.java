package com.javainterview.common.constant;

/**
 * Redis key 统一前缀，业务 key 按 interview:{module}:{biz}:{id} 组织。
 */
public final class RedisKeyConstant {

    public static final String PREFIX = "interview:";
    public static final String AUTH_TOKEN = PREFIX + "auth:token:";
    public static final String IDEMPOTENT_KEY = PREFIX + "idempotent:";
    public static final String LOGIN_ATTEMPT = PREFIX + "security:login:";

    private RedisKeyConstant() {
    }
}
