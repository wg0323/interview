package com.javainterview.framework.security.idempotent;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 幂等异常，HTTP 状态码必须真实输出 400/409/422。
 */
@Getter
public class IdempotencyException extends RuntimeException {

    private final HttpStatus status;

    public IdempotencyException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }
}
