package com.javainterview.sms.config;

import java.time.Duration;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 短信验证码配置；mock 模式不真正发短信，验证码固定取 mock-code。
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "sms")
public class SmsProperties {

    private boolean mockEnabled = true;

    private String mockCode = "123456";

    private Duration codeTtl = Duration.ofMinutes(5);

    private Duration resendInterval = Duration.ofSeconds(60);

    private int dailyLimit = 5;
}
