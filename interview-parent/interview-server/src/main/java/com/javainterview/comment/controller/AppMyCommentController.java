package com.javainterview.comment.controller;

import com.javainterview.comment.dto.MyCommentQueryDTO;
import com.javainterview.comment.service.CommentService;
import com.javainterview.comment.vo.MyCommentItemVO;
import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.response.PageResult;
import com.javainterview.common.response.Result;
import com.javainterview.framework.config.OpenApiConfig;
import com.javainterview.framework.security.CurrentUserProvider;
import com.javainterview.framework.security.LoginUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 我的评论：面经评论与题目纠错，含目标已删除标记。
 */
@Tag(name = "小程序我的评论", description = "查询本人发表的评论与纠错")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
@RestController
@RequestMapping("/api/app/me/comments")
@RequiredArgsConstructor
public class AppMyCommentController {

    private final CommentService commentService;
    private final CurrentUserProvider currentUserProvider;

    @Operation(summary = "分页查询我的评论", description = "目标已删除时 targetDeleted 为 true")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @GetMapping
    public Result<PageResult<MyCommentItemVO>> page(
            @ParameterObject MyCommentQueryDTO query) {
        LoginUser loginUser = currentUserProvider.getLoginUser();
        if (loginUser == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED.getCode(), "未登录");
        }
        return Result.ok(commentService.pageMine(loginUser.id(), query));
    }
}
