package com.javainterview.common.constant;

/**
 * Redis key 统一前缀，业务 key 按 interview:{module}:{biz}:{id} 组织。
 */
public final class RedisKeyConstant {

    public static final String PREFIX = "interview:";
    public static final String AUTH_TOKEN = PREFIX + "auth:token:";
    public static final String IDEMPOTENT_KEY = PREFIX + "idempotent:";
    public static final String LOGIN_ATTEMPT = PREFIX + "security:login:";
    public static final String SMS_PHONE_CODE = PREFIX + "sms:phone:code:";
    public static final String SMS_PHONE_FAIL = PREFIX + "sms:phone:fail:";
    public static final String RATE_LIMIT = PREFIX + "limit:";
    public static final String WECHAT_ACCESS_TOKEN = PREFIX + "wechat:token:access:";

    private RedisKeyConstant() {
    }
}
