package com.javainterview.auth.controller;

import com.javainterview.auth.dto.AppLoginDTO;
import com.javainterview.auth.dto.WechatPhoneDTO;
import com.javainterview.auth.service.AppAuthService;
import com.javainterview.auth.vo.AppLoginVO;
import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.response.Result;
import com.javainterview.framework.config.OpenApiConfig;
import com.javainterview.framework.security.CurrentUserProvider;
import com.javainterview.framework.security.LoginUser;
import com.javainterview.framework.security.idempotent.Idempotent;
import com.javainterview.framework.security.idempotent.IdempotencyHeaders;
import com.javainterview.user.converter.AppUserConverter;
import com.javainterview.user.service.PhoneBindService;
import com.javainterview.user.vo.AppUserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 小程序认证入口。
 */
@Tag(name = "小程序认证", description = "微信静默登录、手机号绑定与退出登录")
@RestController
@RequestMapping("/api/app/auth")
@RequiredArgsConstructor
public class AppAuthController {

    private final AppAuthService appAuthService;
    private final PhoneBindService phoneBindService;
    private final CurrentUserProvider currentUserProvider;

    @Operation(summary = "小程序静默登录",
            description = "用 wx.login 的 code 换取 openid，首次登录自动建号；认证接口不接入幂等")
    @ApiResponse(responseCode = "200", description = "登录成功，返回访问令牌与用户资料")
    @PostMapping("/login")
    public Result<AppLoginVO> login(@Valid @RequestBody AppLoginDTO dto) {
        return Result.ok(appAuthService.login(dto));
    }

    @Operation(summary = "绑定手机号",
            description = "用 getPhoneNumber 的 code 换取手机号；已绑其他账号的手机号返回 409")
    @ApiResponse(responseCode = "200", description = "绑定成功，返回最新用户资料")
    @ApiResponse(responseCode = "409", description = "手机号已绑定其他账号")
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
    @Idempotent
    @PostMapping("/phone")
    public Result<AppUserVO> bindPhone(
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest,
            @Valid @RequestBody WechatPhoneDTO dto) {
        LoginUser loginUser = currentUserProvider.getLoginUser();
        if (loginUser == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED.getCode(), "未登录");
        }
        return Result.ok(AppUserConverter.toVO(
                phoneBindService.bindByWechatCode(loginUser.id(), dto.getCode())));
    }

    @Operation(summary = "退出登录", description = "将当前令牌从 Redis 白名单移除，令牌立即失效")
    @ApiResponse(responseCode = "200", description = "退出成功")
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
    @PostMapping("/logout")
    public Result<Void> logout() {
        appAuthService.logout();
        return Result.ok();
    }
}
