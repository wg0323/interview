package com.javainterview.common.exception;

/**
 * 依赖服务暂不可用，按 HTTP 503 返回。
 */
public class ServiceUnavailableException extends RuntimeException {

    public ServiceUnavailableException(String message) {
        super(message);
    }

    public ServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
