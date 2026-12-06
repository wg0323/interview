package com.javainterview.storage.controller;

import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.response.Result;
import com.javainterview.framework.config.OpenApiConfig;
import com.javainterview.framework.security.CurrentUserProvider;
import com.javainterview.framework.security.LoginUser;
import com.javainterview.framework.security.idempotent.Idempotent;
import com.javainterview.framework.security.idempotent.IdempotencyHeaders;
import com.javainterview.storage.dto.AvatarBindDTO;
import com.javainterview.storage.dto.PresignDTO;
import com.javainterview.storage.service.AvatarService;
import com.javainterview.storage.vo.PresignResultVO;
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
 * 小程序头像上传：预签名直传，再绑定对象 key。
 */
@Tag(name = "小程序上传", description = "头像预签名与绑定")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
@RestController
@RequestMapping("/api/app/me")
@RequiredArgsConstructor
public class AppStorageController {

    private final AvatarService avatarService;
    private final CurrentUserProvider currentUserProvider;

    @Operation(summary = "头像预签名上传地址", description = "返回 MinIO 预签名 PUT 地址，10 分钟内有效")
    @ApiResponse(responseCode = "200", description = "生成成功")
    @ApiResponse(responseCode = "400", description = "文件类型不合法")
    @Idempotent
    @PostMapping("/avatar/presign")
    public Result<PresignResultVO> presignAvatar(
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest,
            @Valid @RequestBody PresignDTO dto) {
        return Result.ok(avatarService.presignAvatar(
                currentUserId(), dto.getContentType()));
    }

    @Operation(summary = "绑定头像", description = "校验对象归属、大小与类型后写入用户头像")
    @ApiResponse(responseCode = "200", description = "绑定成功，返回最新用户资料")
    @ApiResponse(responseCode = "403", description = "对象不属于当前用户")
    @Idempotent
    @PostMapping("/avatar")
    public Result<AppUserVO> bindAvatar(
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest,
            @Valid @RequestBody AvatarBindDTO dto) {
        return Result.ok(avatarService.bindAvatar(
                currentUserId(), dto.getObjectKey()));
    }

    private Long currentUserId() {
        LoginUser loginUser = currentUserProvider.getLoginUser();
        if (loginUser == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED.getCode(), "未登录");
        }
        return loginUser.id();
    }
}
