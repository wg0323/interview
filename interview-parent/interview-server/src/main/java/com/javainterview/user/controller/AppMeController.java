package com.javainterview.user.controller;

import com.example.auth.core.session.SessionService;
import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.response.Result;
import com.javainterview.framework.config.OpenApiConfig;
import com.javainterview.framework.security.CurrentUserProvider;
import com.javainterview.framework.security.LoginUser;
import com.javainterview.framework.security.idempotent.Idempotent;
import com.javainterview.framework.security.idempotent.IdempotencyHeaders;
import com.javainterview.notification.service.NotificationService;
import com.javainterview.user.converter.AppUserConverter;
import com.javainterview.user.dto.PhoneBindDTO;
import com.javainterview.user.dto.PhoneCodeDTO;
import com.javainterview.user.dto.ProfileUpdateDTO;
import com.javainterview.user.service.AppUserService;
import com.javainterview.user.service.PhoneBindService;
import com.javainterview.user.vo.AppProfileVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 小程序「我的」：资料读写、手机号换绑与账号注销。
 */
@Tag(name = "小程序我的", description = "资料、手机号换绑与账号注销")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
@RestController
@RequestMapping("/api/app/me")
@RequiredArgsConstructor
public class AppMeController {

    private final AppUserService appUserService;
    private final PhoneBindService phoneBindService;
    /** import profile 不装配认证设施，延迟取避免上下文启动失败 */
    private final ObjectProvider<SessionService> sessionServiceProvider;
    private final NotificationService notificationService;
    private final CurrentUserProvider currentUserProvider;

    @Operation(summary = "查询我的资料", description = "手机号只返回后四位；含未读消息数")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @ApiResponse(responseCode = "404", description = "用户不存在或已注销")
    @GetMapping
    public Result<AppProfileVO> profile() {
        Long userId = currentUserId();
        AppProfileVO vo = AppUserConverter.toProfileVO(appUserService.getActive(userId));
        vo.setUnreadMessageCount(notificationService.countUnread(userId));
        return Result.ok(vo);
    }

    @Operation(summary = "修改昵称", description = "昵称 2~16 字，未通过内容安全检测返回 400")
    @ApiResponse(responseCode = "200", description = "修改成功，返回最新资料")
    @ApiResponse(responseCode = "400", description = "昵称不合法")
    @Idempotent
    @PutMapping
    public Result<AppProfileVO> updateProfile(
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest,
            @Valid @RequestBody ProfileUpdateDTO dto) {
        return Result.ok(AppUserConverter.toProfileVO(
                appUserService.updateNickname(currentUserId(), dto.getNickname())));
    }

    @Operation(summary = "发送换绑验证码", description = "60 秒冷却、每日 5 次；mock 模式验证码固定为 123456")
    @ApiResponse(responseCode = "200", description = "发送成功")
    @ApiResponse(responseCode = "429", description = "发送过于频繁")
    @PostMapping("/phone/code")
    public Result<Void> sendPhoneCode(@Valid @RequestBody PhoneCodeDTO dto) {
        phoneBindService.sendRebindCode(currentUserId(), dto.getPhone());
        return Result.ok();
    }

    @Operation(summary = "换绑手机号", description = "校验短信验证码后换绑；号码已绑定其他账号返回 409")
    @ApiResponse(responseCode = "200", description = "换绑成功，返回最新资料")
    @ApiResponse(responseCode = "400", description = "验证码错误或已过期")
    @ApiResponse(responseCode = "409", description = "手机号已绑定其他账号")
    @Idempotent
    @PostMapping("/phone")
    public Result<AppProfileVO> bindPhone(
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest,
            @Valid @RequestBody PhoneBindDTO dto) {
        return Result.ok(AppUserConverter.toProfileVO(
                phoneBindService.rebind(currentUserId(), dto.getPhone(), dto.getCode())));
    }

    @Operation(summary = "注销账号",
            description = "资料与手机号匿名化、全部会话立即失效；面经与评论保留并展示为「已注销用户」")
    @ApiResponse(responseCode = "200", description = "注销成功")
    @DeleteMapping
    public Result<Void> deactivate() {
        Long userId = currentUserId();
        appUserService.deactivate(userId);
        sessionServiceProvider.getObject().revokeUser(userId, "DEACTIVATE");
        return Result.ok();
    }

    private Long currentUserId() {
        LoginUser loginUser = currentUserProvider.getLoginUser();
        if (loginUser == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED.getCode(), "未登录");
        }
        return loginUser.id();
    }
}
