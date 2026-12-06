package com.javainterview.common.exception;

import lombok.Getter;

/**
 * 业务错误码，code 用于接口返回，message 面向调用方。
 */
@Getter
public enum ErrorCode {

    BAD_REQUEST(40000, "请求参数不合法"),
    UNAUTHORIZED(40100, "未登录或登录已过期"),
    FORBIDDEN(40300, "无权操作"),
    NOT_FOUND(40400, "资源不存在"),
    CONFLICT(40900, "请求冲突"),
    IDEMPOTENT_KEY_INVALID(40001, "Idempotency-Key 不合法"),
    IDEMPOTENT_DIGEST_INVALID(40002, "Content-Digest 不合法"),
    SMS_CODE_INVALID(40003, "验证码错误或已过期"),
    IDEMPOTENT_FINGERPRINT_MISMATCH(42200, "相同幂等键的请求内容不一致"),
    IDEMPOTENT_IN_PROGRESS(40901, "相同请求正在处理中"),
    PHONE_ALREADY_BOUND(40902, "该手机号已绑定其他账号"),
    TOO_MANY_REQUESTS(42900, "请求过于频繁，请稍后再试"),
    SERVICE_UNAVAILABLE(50300, "服务暂不可用"),
    INTERNAL_ERROR(50000, "服务内部错误");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
