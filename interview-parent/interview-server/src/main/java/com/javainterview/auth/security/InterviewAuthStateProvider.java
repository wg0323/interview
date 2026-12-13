package com.javainterview.auth.security;

import com.example.auth.core.model.AuthState;
import com.example.auth.core.spi.AuthStateProvider;
import com.javainterview.admin.constant.AdminStatus;
import com.javainterview.admin.entity.AdminUser;
import com.javainterview.admin.service.AdminUserService;
import com.javainterview.user.constant.UserStatus;
import com.javainterview.user.entity.AppUser;
import com.javainterview.user.service.AppUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 账号状态来源：admin 查 admin_user.status，app 查 app_user（封禁即停用，禁言仍可登录）。
 */
@Component
@RequiredArgsConstructor
public class InterviewAuthStateProvider implements AuthStateProvider {

    private static final String CLIENT_ADMIN = "admin";

    private final AdminUserService adminUserService;
    private final AppUserService appUserService;

    @Override
    public AuthState load(String clientId, Long userId) {
        if (userId == null) {
            return AuthState.disabledState();
        }
        boolean enabled = CLIENT_ADMIN.equalsIgnoreCase(clientId)
                ? adminEnabled(userId)
                : appEnabled(userId);
        return new AuthState(enabled, false);
    }

    private boolean adminEnabled(Long userId) {
        AdminUser adminUser = adminUserService.getById(userId);
        return adminUser != null && Integer.valueOf(AdminStatus.NORMAL).equals(adminUser.getStatus());
    }

    private boolean appEnabled(Long userId) {
        AppUser user = appUserService.getById(userId);
        return user != null && !Integer.valueOf(UserStatus.BANNED).equals(user.getStatus());
    }
}
