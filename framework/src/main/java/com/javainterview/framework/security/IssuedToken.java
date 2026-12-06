package com.javainterview.framework.security;

/**
 * 签发结果，expiresInSeconds 供前端计算过期时间。
 */
public record IssuedToken(String token, int expiresInSeconds) {
}
