package com.javainterview.framework.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * JWT 签发与解析；token 同时写入 Redis 白名单以支持登出撤销。
 */
@Component
@RequiredArgsConstructor
public class JwtTokenService {

    private static final String CLAIM_TYPE = "typ";
    private static final String CLAIM_NAME = "name";
    private static final int MIN_SECRET_BYTES = 32;

    private final JwtProperties properties;
    private final TokenStore tokenStore;

    private SecretKey secretKey;

    @PostConstruct
    public void init() {
        String secret = properties.getSecret();
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
            throw new IllegalStateException("security.jwt.secret 至少 " + MIN_SECRET_BYTES + " 字节");
        }
        secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public IssuedToken issue(LoginUser loginUser) {
        Duration ttl = properties.ttlOf(loginUser.type());
        Instant now = Instant.now();
        String tokenId = UUID.randomUUID().toString();
        String token = Jwts.builder()
                .issuer(properties.getIssuer())
                .subject(String.valueOf(loginUser.id()))
                .id(tokenId)
                .claim(CLAIM_TYPE, loginUser.type().name())
                .claim(CLAIM_NAME, loginUser.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(ttl)))
                .signWith(secretKey)
                .compact();
        tokenStore.save(tokenId, loginUser.type(), loginUser.id(), ttl);
        return new IssuedToken(token, (int) ttl.toSeconds());
    }

    public LoginUser parse(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .requireIssuer(properties.getIssuer())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        LoginUserType type = LoginUserType.valueOf(claims.get(CLAIM_TYPE, String.class));
        Long userId = Long.valueOf(claims.getSubject());
        String name = claims.get(CLAIM_NAME, String.class);
        return new LoginUser(type, userId, name, claims.getId());
    }
}
