package com.javainterview.framework.ratelimit;

import com.javainterview.common.constant.RedisKeyConstant;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RRateLimiter;
import org.redisson.api.RateIntervalUnit;
import org.redisson.api.RateType;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

/**
 * Redis 令牌桶限流：按业务与主体独立计数，超限返回 false。
 */
@Component
@RequiredArgsConstructor
public class RateLimiter {

    private final RedissonClient redissonClient;

    /**
     * 在 interval 时间窗内最多允许 permits 次。
     */
    public boolean tryAcquire(String biz, String subject, long permits, Duration interval) {
        RRateLimiter limiter = redissonClient.getRateLimiter(
                RedisKeyConstant.RATE_LIMIT + biz + ":" + subject);
        limiter.trySetRate(RateType.OVERALL, permits, interval.toSeconds(), RateIntervalUnit.SECONDS);
        limiter.expire(interval.multipliedBy(2));
        return limiter.tryAcquire();
    }
}
