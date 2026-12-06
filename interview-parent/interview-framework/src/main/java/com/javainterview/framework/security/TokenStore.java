package com.javainterview.framework.security;

import java.time.Duration;

/**
 * 可撤销 token 的存储，登录写入、请求校验、登出删除。
 */
public interface TokenStore {

    void save(String tokenId, LoginUserType type, Long userId, Duration ttl);

    boolean isActive(String tokenId, LoginUserType type, Long userId);

    void remove(String tokenId);
}
