package com.javainterview.sms.client;

import com.javainterview.sms.config.SmsProperties;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 本地联调与测试用短信桩：不发送真实短信，验证码固定并写日志，手机号只显示后四位。
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "sms", name = "mock-enabled", havingValue = "true",
        matchIfMissing = true)
public class MockSmsSender implements SmsSender {

    private final SmsProperties properties;

    @PostConstruct
    public void checkConfig() {
        log.warn("短信当前使用 mock 实现，验证码固定为 {}；上线前必须接入短信服务商",
                properties.getMockCode());
    }

    @Override
    public void send(String phone, String code) {
        log.info("模拟短信发送: phone=****{}", phone.substring(phone.length() - 4));
    }
}
