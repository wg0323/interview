package com.javainterview.comment.controller;

import com.javainterview.comment.dto.CommentCreateDTO;
import com.javainterview.comment.dto.CommentQueryDTO;
import com.javainterview.comment.service.CommentService;
import com.javainterview.comment.vo.CommentVO;
import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.response.PageResult;
import com.javainterview.common.response.Result;
import com.javainterview.framework.config.OpenApiConfig;
import com.javainterview.framework.security.CurrentUserProvider;
import com.javainterview.framework.security.LoginUser;
import com.javainterview.framework.security.idempotent.Idempotent;
import com.javainterview.framework.security.idempotent.IdempotencyHeaders;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 小程序评论与纠错：浏览免登录，发表/删除需登录并绑定手机号。
 */
@Tag(name = "小程序评论", description = "题目纠错与面经评论、一级回复")
@RestController
@RequestMapping("/api/app/comments")
@RequiredArgsConstructor
public class AppCommentController {

    private final CommentService commentService;
    private final CurrentUserProvider currentUserProvider;

    @Operation(summary = "分页查询评论", description = "仅返回已发布内容，一级评论带一级回复")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @GetMapping
    public Result<PageResult<CommentVO>> page(@ParameterObject CommentQueryDTO query) {
        return Result.ok(commentService.pageApp(query));
    }

    @Operation(summary = "发表评论或纠错",
            description = "需绑定手机号；机审通过直接发布，命中或异常转待审；题目评论必填纠错类型")
    @ApiResponse(responseCode = "200", description = "发表成功，返回评论 ID")
    @ApiResponse(responseCode = "403", description = "未绑定手机号或账号被禁言")
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
    @Idempotent
    @PostMapping
    public Result<Long> create(
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest,
            @Valid @RequestBody CommentCreateDTO dto) {
        return Result.ok(commentService.create(dto, currentUserId()));
    }

    @Operation(summary = "删除自己的评论", description = "删除一级评论时其下一级回复一并隐藏")
    @ApiResponse(responseCode = "200", description = "删除成功")
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "评论 ID", required = true) @PathVariable Long id) {
        commentService.delete(id, currentUserId());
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
