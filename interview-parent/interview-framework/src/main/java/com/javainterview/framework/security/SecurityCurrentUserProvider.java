package com.javainterview.framework.security;

import com.example.auth.core.model.AuthPrincipal;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * 从 Spring Security 上下文读取当前登录主体，把 starter 的 AuthPrincipal 适配为项目内 LoginUser。
 */
@Component
public class SecurityCurrentUserProvider implements CurrentUserProvider {

    private static final String CLIENT_ADMIN = "admin";

    @Override
    public LoginUser getLoginUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof AuthPrincipal authPrincipal) {
            return new LoginUser(typeOf(authPrincipal.clientId()), authPrincipal.userId(),
                    authPrincipal.displayName(), authPrincipal.familyId());
        }
        return null;
    }

    @Override
    public String getUserId() {
        LoginUser loginUser = getLoginUser();
        return loginUser == null ? null : loginUser.subject();
    }

    private LoginUserType typeOf(String clientId) {
        return CLIENT_ADMIN.equalsIgnoreCase(clientId) ? LoginUserType.ADMIN : LoginUserType.APP;
    }
}
