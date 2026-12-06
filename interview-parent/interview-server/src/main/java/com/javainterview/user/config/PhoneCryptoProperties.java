package com.javainterview.user.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 手机号加解密配置；生产必须由环境变量覆盖，禁止提交真实密钥。
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "phone.crypto")
public class PhoneCryptoProperties {

    private String aesKey;

    private String hmacKey;
}
