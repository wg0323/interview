package com.javainterview.auth.security;

import com.example.auth.core.config.GrantType;
import com.example.auth.core.error.AuthException;
import com.example.auth.core.model.AuthPrincipal;
import com.example.auth.core.model.LoginCommand;
import com.example.auth.core.spi.PrincipalLoader;
import com.javainterview.admin.constant.AdminStatus;
import com.javainterview.admin.entity.AdminUser;
import com.javainterview.admin.service.AdminUserService;
import com.javainterview.user.entity.AppUser;
import com.javainterview.user.service.AppUserService;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 统一身份加载：按端隔离账号域，admin 查 admin_user，app 按微信 openid 建号。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class InterviewPrincipalLoader implements PrincipalLoader {

    private static final String CLIENT_ADMIN = "admin";

    /** 账号不存在时也执行一次 BCrypt，抹平时间差，避免枚举管理员账号 */
    private static final String DUMMY_PASSWORD_HASH =
            "$2a$10$6ql8BemM/BRcY7Ioy.a0Nu.9xawCJR6V4nmRwRRWmZ2v1HPVULicC";

    private final AdminUserService adminUserService;
    private final AppUserService appUserService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public AuthPrincipal load(LoginCommand command) {
        if (CLIENT_ADMIN.equalsIgnoreCase(command.clientId())) {
            return loadAdmin(command);
        }
        return loadApp(command);
    }

    private AuthPrincipal loadAdmin(LoginCommand command) {
        if (command.grantType() != GrantType.PASSWORD) {
            throw AuthException.unsupportedGrant();
        }
        String username = command.username() == null ? "" : command.username().trim();
        AdminUser adminUser = adminUserService.getByUsername(username);
        String passwordHash = adminUser == null ? DUMMY_PASSWORD_HASH : adminUser.getPasswordHash();
        boolean passwordMatched = passwordEncoder.matches(command.password(), passwordHash);
        if (adminUser == null || !passwordMatched) {
            throw AuthException.loginFailed();
        }
        // 停用账号由 AuthStateProvider 返回 40105，这里不再记录登录时间
        if (Integer.valueOf(AdminStatus.NORMAL).equals(adminUser.getStatus())) {
            AdminUser loginTime = new AdminUser();
            loginTime.setId(adminUser.getId());
            loginTime.setLastLoginTime(LocalDateTime.now());
            adminUserService.updateById(loginTime);
        }
        return AuthPrincipal.of(adminUser.getId(), adminUser.getUsername());
    }

    private AuthPrincipal loadApp(LoginCommand command) {
        if (command.grantType() != GrantType.WECHAT_OPENID) {
            throw AuthException.unsupportedGrant();
        }
        String openid = command.verifiedOpenid();
        if (openid == null || openid.isBlank()) {
            throw AuthException.wechatCodeInvalid();
        }
        AppUser user = appUserService.findOrCreateByOpenid(openid);
        return AuthPrincipal.of(user.getId(), user.getNickname());
    }
}
