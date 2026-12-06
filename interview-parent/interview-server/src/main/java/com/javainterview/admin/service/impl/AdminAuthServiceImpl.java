package com.javainterview.admin.service.impl;

import com.javainterview.admin.constant.AdminStatus;
import com.javainterview.admin.converter.AdminUserConverter;
import com.javainterview.admin.dto.AdminLoginDTO;
import com.javainterview.admin.entity.AdminUser;
import com.javainterview.admin.service.AdminAuthService;
import com.javainterview.admin.service.AdminUserService;
import com.javainterview.admin.vo.AdminLoginVO;
import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.framework.security.CurrentUserProvider;
import com.javainterview.framework.security.IssuedToken;
import com.javainterview.framework.security.JwtTokenService;
import com.javainterview.framework.security.LoginAttemptGuard;
import com.javainterview.framework.security.LoginUser;
import com.javainterview.framework.security.LoginUserType;
import com.javainterview.framework.security.TokenStore;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 管理后台认证实现：单管理员 + BCrypt + 失败次数限制 + 可撤销 JWT。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminAuthServiceImpl implements AdminAuthService {

    private static final String LOGIN_SCOPE = "admin";

    /** 账号不存在时也执行一次 BCrypt，抹平时间差，避免枚举管理员账号 */
    private static final String DUMMY_PASSWORD_HASH =
            "$2a$10$6ql8BemM/BRcY7Ioy.a0Nu.9xawCJR6V4nmRwRRWmZ2v1HPVULicC";

    private final AdminUserService adminUserService;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final TokenStore tokenStore;
    private final LoginAttemptGuard loginAttemptGuard;
    private final CurrentUserProvider currentUserProvider;

    @Override
    public AdminLoginVO login(AdminLoginDTO dto, String clientIp) {
        String username = dto.getUsername().trim();
        String subject = username + "@" + clientIp;
        loginAttemptGuard.checkAllowed(LOGIN_SCOPE, subject);

        AdminUser adminUser = adminUserService.getByUsername(username);
        String passwordHash = adminUser == null ? DUMMY_PASSWORD_HASH : adminUser.getPasswordHash();
        boolean passwordMatched = passwordEncoder.matches(dto.getPassword(), passwordHash);
        if (adminUser == null || !passwordMatched) {
            loginAttemptGuard.recordFailure(LOGIN_SCOPE, subject);
            throw new BizException(ErrorCode.UNAUTHORIZED.getCode(), "用户名或密码错误");
        }
        if (adminUser.getStatus() == null || adminUser.getStatus() != AdminStatus.NORMAL) {
            throw new BizException(ErrorCode.FORBIDDEN.getCode(), "管理员账号已停用");
        }
        loginAttemptGuard.reset(LOGIN_SCOPE, subject);

        AdminUser loginTime = new AdminUser();
        loginTime.setId(adminUser.getId());
        loginTime.setLastLoginTime(LocalDateTime.now());
        adminUserService.updateById(loginTime);

        LoginUser loginUser = new LoginUser(LoginUserType.ADMIN, adminUser.getId(),
                adminUser.getUsername(), null);
        IssuedToken issuedToken = jwtTokenService.issue(loginUser);
        AdminLoginVO vo = new AdminLoginVO();
        vo.setAccessToken(issuedToken.token());
        vo.setExpiresIn(issuedToken.expiresInSeconds());
        vo.setAdmin(AdminUserConverter.toVO(adminUser));
        log.info("管理员登录: adminId={}", adminUser.getId());
        return vo;
    }

    @Override
    public void logout() {
        LoginUser loginUser = currentUserProvider.getLoginUser();
        if (loginUser != null) {
            tokenStore.remove(loginUser.tokenId());
        }
    }
}
