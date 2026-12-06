package com.javainterview.framework.security;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

/**
 * 当前登录主体，存入 Spring Security 上下文。
 */
public record LoginUser(LoginUserType type, Long id, String name, String tokenId) {

    public String subject() {
        return type.name().toLowerCase(Locale.ROOT) + ":" + id;
    }

    public Collection<GrantedAuthority> authorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + type.name()));
    }
}
