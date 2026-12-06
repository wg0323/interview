package com.javainterview.user.controller;

import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.response.PageResult;
import com.javainterview.common.response.Result;
import com.javainterview.framework.config.OpenApiConfig;
import com.javainterview.framework.security.CurrentUserProvider;
import com.javainterview.framework.security.LoginUser;
import com.javainterview.framework.security.idempotent.Idempotent;
import com.javainterview.framework.security.idempotent.IdempotencyHeaders;
import com.javainterview.user.dto.AdminPunishDTO;
import com.javainterview.user.dto.AdminUserQueryDTO;
import com.javainterview.user.service.AppUserAdminService;
import com.javainterview.user.vo.AdminAppUserDetailVO;
import com.javainterview.user.vo.AdminAppUserItemVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台用户管理：检索、详情与处罚。
 */
@Tag(name = "后台用户管理", description = "用户检索、内容统计与处罚")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminAppUserController {

    private final AppUserAdminService appUserAdminService;
    private final CurrentUserProvider currentUserProvider;

    @Operation(summary = "分页查询用户", description = "关键词匹配昵称或手机号后四位")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @GetMapping
    public Result<PageResult<AdminAppUserItemVO>> page(
            @ParameterObject AdminUserQueryDTO query) {
        return Result.ok(appUserAdminService.page(query));
    }

    @Operation(summary = "查询用户详情", description = "含面经数、评论数与手机号绑定状态")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @ApiResponse(responseCode = "404", description = "用户不存在")
    @GetMapping("/{id}")
    public Result<AdminAppUserDetailVO> detail(
            @Parameter(description = "用户 ID", required = true) @PathVariable Long id) {
        return Result.ok(appUserAdminService.getDetail(id));
    }

    @Operation(summary = "处罚用户",
            description = "warn / mute7 / mute30 / muteForever / ban / unban，动作写审计日志")
    @ApiResponse(responseCode = "200", description = "处罚成功")
    @ApiResponse(responseCode = "400", description = "处罚类型不合法")
    @Idempotent
    @PostMapping("/{id}/punish")
    public Result<Void> punish(
            @Parameter(description = "用户 ID", required = true) @PathVariable Long id,
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest,
            @Valid @RequestBody AdminPunishDTO dto,
            HttpServletRequest request) {
        LoginUser loginUser = currentUserProvider.getLoginUser();
        if (loginUser == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED.getCode(), "未登录");
        }
        appUserAdminService.punish(id, dto, loginUser.id(), request.getRemoteAddr());
        return Result.ok();
    }
}
