package com.javainterview.framework.security;

import com.javainterview.common.constant.RedisKeyConstant;
import java.time.Duration;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.springframework.stereotype.Component;

/**
 * Redis 白名单实现 token 可撤销，值为「类型:用户ID」，与 token 同 TTL。
 */
@Component
@RequiredArgsConstructor
public class RedisTokenStore implements TokenStore {

    private final RedissonClient redissonClient;

    @Override
    public void save(String tokenId, LoginUserType type, Long userId, Duration ttl) {
        bucket(tokenId).set(value(type, userId), ttl.toMillis(), TimeUnit.MILLISECONDS);
    }

    @Override
    public boolean isActive(String tokenId, LoginUserType type, Long userId) {
        String stored = bucket(tokenId).get();
        return stored != null && stored.equals(value(type, userId));
    }

    @Override
    public void remove(String tokenId) {
        bucket(tokenId).delete();
    }

    private RBucket<String> bucket(String tokenId) {
        return redissonClient.getBucket(RedisKeyConstant.AUTH_TOKEN + tokenId, StringCodec.INSTANCE);
    }

    private String value(LoginUserType type, Long userId) {
        return type.name().toLowerCase(Locale.ROOT) + ":" + userId;
    }
}
