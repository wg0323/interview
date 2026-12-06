package com.javainterview.admin.controller;

import com.javainterview.admin.dto.AdminLoginDTO;
import com.javainterview.admin.service.AdminAuthService;
import com.javainterview.admin.vo.AdminLoginVO;
import com.javainterview.common.response.Result;
import com.javainterview.framework.config.OpenApiConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理后台认证入口。
 */
@Tag(name = "后台认证", description = "管理员登录与退出登录，单管理员账号")
@RestController
@RequestMapping("/api/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    @Operation(summary = "管理员登录",
            description = "账号密码登录，连续失败 5 次锁定 5 分钟；认证接口不接入幂等")
    @ApiResponse(responseCode = "200", description = "登录成功，返回访问令牌与管理员信息")
    @PostMapping("/login")
    public Result<AdminLoginVO> login(@Valid @RequestBody AdminLoginDTO dto,
                                      HttpServletRequest request) {
        return Result.ok(adminAuthService.login(dto, request.getRemoteAddr()));
    }

    @Operation(summary = "管理员退出登录", description = "将当前令牌从 Redis 白名单移除，令牌立即失效")
    @ApiResponse(responseCode = "200", description = "退出成功")
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
    @PostMapping("/logout")
    public Result<Void> logout() {
        adminAuthService.logout();
        return Result.ok();
    }
}
