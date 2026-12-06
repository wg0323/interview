package com.javainterview.framework.security;

import com.javainterview.common.constant.RedisKeyConstant;
import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.util.DigestUtils;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RAtomicLong;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

/**
 * 登录失败次数限制：同一账号与来源 5 分钟内最多 5 次失败。
 */
@Component
@RequiredArgsConstructor
public class LoginAttemptGuard {

    private static final int MAX_FAILURES = 5;
    private static final Duration WINDOW = Duration.ofMinutes(5);

    private final RedissonClient redissonClient;

    public void checkAllowed(String scope, String subject) {
        if (counter(scope, subject).get() >= MAX_FAILURES) {
            throw new BizException(ErrorCode.TOO_MANY_REQUESTS.getCode(),
                    "登录失败次数过多，请 5 分钟后再试");
        }
    }

    public void recordFailure(String scope, String subject) {
        RAtomicLong counter = counter(scope, subject);
        counter.incrementAndGet();
        counter.expire(WINDOW);
    }

    public void reset(String scope, String subject) {
        counter(scope, subject).delete();
    }

    private RAtomicLong counter(String scope, String subject) {
        return redissonClient.getAtomicLong(
                RedisKeyConstant.LOGIN_ATTEMPT + scope + ":" + DigestUtils.sha256Hex(subject));
    }
}
