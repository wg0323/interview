package com.javainterview.sms.service.impl;

import com.javainterview.common.constant.RedisKeyConstant;
import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.util.PhoneUtils;
import com.javainterview.framework.ratelimit.RateLimiter;
import com.javainterview.sms.client.SmsSender;
import com.javainterview.sms.config.SmsProperties;
import com.javainterview.sms.service.SmsCodeService;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RAtomicLong;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.springframework.stereotype.Service;

/**
 * 验证码发送与校验：60 秒冷却、每日上限、5 分钟后失效、最多错 5 次。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SmsCodeServiceImpl implements SmsCodeService {

    private static final String SEPARATOR = "|";
    private static final int MAX_VERIFY_FAILURES = 5;

    private final SmsSender smsSender;
    private final SmsProperties properties;
    private final RateLimiter rateLimiter;
    private final RedissonClient redissonClient;
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public void send(Long userId, String phone) {
        if (!PhoneUtils.isValid(phone)) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "手机号格式不正确");
        }
        if (!rateLimiter.tryAcquire("sms:phone", userId.toString(), 1,
                properties.getResendInterval())) {
            throw new BizException(ErrorCode.TOO_MANY_REQUESTS.getCode(), "验证码发送过于频繁，请稍后再试");
        }
        if (!rateLimiter.tryAcquire("sms:phone:daily", userId.toString(),
                properties.getDailyLimit(), Duration.ofDays(1))) {
            throw new BizException(ErrorCode.TOO_MANY_REQUESTS.getCode(), "今日验证码发送次数已达上限");
        }
        String code = generateCode();
        bucket(userId).set(phone + SEPARATOR + code,
                properties.getCodeTtl().toMillis(), TimeUnit.MILLISECONDS);
        failCounter(userId).delete();
        smsSender.send(phone, code);
    }

    @Override
    public void verify(Long userId, String phone, String code) {
        if (!PhoneUtils.isValid(phone)) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "手机号格式不正确");
        }
        RBucket<String> bucket = bucket(userId);
        String stored = bucket.get();
        if (stored == null) {
            throw new BizException(ErrorCode.SMS_CODE_INVALID.getCode(), "验证码已过期，请重新获取");
        }
        RAtomicLong failures = failCounter(userId);
        if (failures.get() >= MAX_VERIFY_FAILURES) {
            bucket.delete();
            throw new BizException(ErrorCode.SMS_CODE_INVALID.getCode(), "验证码错误次数过多，请重新获取");
        }
        String[] parts = stored.split("\\|", 2);
        boolean matched = parts.length == 2
                && parts[0].equals(phone)
                && parts[1].equals(code);
        if (!matched) {
            long attempts = failures.incrementAndGet();
            failures.expire(properties.getCodeTtl());
            if (attempts >= MAX_VERIFY_FAILURES) {
                bucket.delete();
            }
            throw new BizException(ErrorCode.SMS_CODE_INVALID.getCode(), "验证码错误或已过期");
        }
        bucket.delete();
        failures.delete();
    }

    private String generateCode() {
        if (properties.isMockEnabled()) {
            return properties.getMockCode();
        }
        return String.format("%06d", secureRandom.nextInt(1_000_000));
    }

    private RBucket<String> bucket(Long userId) {
        return redissonClient.getBucket(
                RedisKeyConstant.SMS_PHONE_CODE + userId, StringCodec.INSTANCE);
    }

    private RAtomicLong failCounter(Long userId) {
        return redissonClient.getAtomicLong(RedisKeyConstant.SMS_PHONE_FAIL + userId);
    }
}
