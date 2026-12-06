package com.javainterview.framework.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.jsonwebtoken.ExpiredJwtException;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JwtTokenServiceTest {

    private JwtProperties properties;
    private InMemoryTokenStore tokenStore;
    private JwtTokenService jwtTokenService;

    @BeforeEach
    void setUp() {
        properties = new JwtProperties();
        properties.setIssuer("interview-test");
        properties.setSecret("unit-test-secret-key-0123456789abcdef");
        properties.setAppTtl(Duration.ofMinutes(5));
        tokenStore = new InMemoryTokenStore();
        jwtTokenService = new JwtTokenService(properties, tokenStore);
        jwtTokenService.init();
    }

    @Test
    void should_parse_same_user_when_token_issued() {
        LoginUser loginUser = new LoginUser(LoginUserType.APP, 123L, "nick", null);

        IssuedToken token = jwtTokenService.issue(loginUser);
        LoginUser parsed = jwtTokenService.parse(token.token());

        assertEquals(LoginUserType.APP, parsed.type());
        assertEquals(123L, parsed.id());
        assertEquals("nick", parsed.name());
        assertNotNull(parsed.tokenId());
        assertEquals(300, token.expiresInSeconds());
        assertEquals("app:123", parsed.subject());
    }

    @Test
    void should_throw_when_token_expired() {
        properties.setAppTtl(Duration.ofSeconds(-1));
        IssuedToken token = jwtTokenService.issue(
                new LoginUser(LoginUserType.APP, 456L, "nick", null));

        assertThrows(ExpiredJwtException.class, () -> jwtTokenService.parse(token.token()));
    }

    @Test
    void should_throw_when_secret_too_short() {
        properties.setSecret("too-short");
        JwtTokenService invalid = new JwtTokenService(properties, tokenStore);

        assertThrows(IllegalStateException.class, invalid::init);
    }

    private static class InMemoryTokenStore implements TokenStore {

        @Override
        public void save(String tokenId, LoginUserType type, Long userId, Duration ttl) {
        }

        @Override
        public boolean isActive(String tokenId, LoginUserType type, Long userId) {
            return true;
        }

        @Override
        public void remove(String tokenId) {
        }
    }
}
