package com.javainterview.framework.security;

import java.time.Duration;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT 配置，secret 至少 32 字节以满足 HS256。
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "security.jwt")
public class JwtProperties {

    private String issuer = "interview";

    private String secret;

    private Duration appTtl = Duration.ofDays(7);

    private Duration adminTtl = Duration.ofHours(12);

    public Duration ttlOf(LoginUserType type) {
        return type == LoginUserType.ADMIN ? adminTtl : appTtl;
    }
}
