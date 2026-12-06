package com.javainterview.notification.controller;

import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.response.PageResult;
import com.javainterview.common.response.Result;
import com.javainterview.framework.config.OpenApiConfig;
import com.javainterview.framework.security.CurrentUserProvider;
import com.javainterview.framework.security.LoginUser;
import com.javainterview.framework.security.idempotent.Idempotent;
import com.javainterview.framework.security.idempotent.IdempotencyHeaders;
import com.javainterview.notification.service.NotificationService;
import com.javainterview.notification.vo.NotificationItemVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 我的消息：站内通知列表与全部已读。
 */
@Tag(name = "小程序我的消息", description = "评论回复、面经审核、纠错与举报结果")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
@RestController
@RequestMapping("/api/app/me/messages")
@RequiredArgsConstructor
public class AppNotificationController {

    private final NotificationService notificationService;
    private final CurrentUserProvider currentUserProvider;

    @Operation(summary = "分页查询我的消息", description = "按时间倒序；unreadOnly=true 只看未读")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @GetMapping
    public Result<PageResult<NotificationItemVO>> page(
            @Parameter(description = "是否只看未读") @RequestParam(required = false) Boolean unreadOnly,
            @Parameter(description = "页码，从 1 开始") @RequestParam(required = false) Integer pageNo,
            @Parameter(description = "每页条数，最大 50") @RequestParam(required = false)
            Integer pageSize) {
        return Result.ok(notificationService.pageMine(currentUserId(), unreadOnly, pageNo,
                pageSize));
    }

    @Operation(summary = "全部标记已读", description = "把当前用户所有未读消息置为已读")
    @ApiResponse(responseCode = "200", description = "操作成功")
    @Idempotent
    @PostMapping("/read-all")
    public Result<Void> readAll(
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest) {
        notificationService.readAll(currentUserId());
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
