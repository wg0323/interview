package com.javainterview.comment.controller;

import com.javainterview.comment.dto.AdminCommentModerateDTO;
import com.javainterview.comment.dto.AdminCommentQueryDTO;
import com.javainterview.comment.dto.CorrectionMarkDTO;
import com.javainterview.comment.service.CommentService;
import com.javainterview.comment.vo.AdminCommentItemVO;
import com.javainterview.comment.vo.CorrectionGroupVO;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台评论审核与纠错聚合，动作写审计日志。
 */
@Tag(name = "后台评论审核", description = "评论审核、风险标记与纠错处理")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminCommentController {

    private final CommentService commentService;
    private final CurrentUserProvider currentUserProvider;

    @Operation(summary = "分页查询评论", description = "按状态与目标类型筛选，含风险标记")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @GetMapping("/comments")
    public Result<PageResult<AdminCommentItemVO>> page(
            @ParameterObject AdminCommentQueryDTO query) {
        return Result.ok(commentService.pageAdmin(query));
    }

    @Operation(summary = "审核评论", description = "approve-通过，delete-删除，risk-通过并标记风险")
    @ApiResponse(responseCode = "200", description = "审核成功")
    @Idempotent
    @PostMapping("/comments/{id}/moderate")
    public Result<Void> moderate(
            @Parameter(description = "评论 ID", required = true) @PathVariable Long id,
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest,
            @Valid @RequestBody AdminCommentModerateDTO dto,
            HttpServletRequest request) {
        commentService.moderate(id, dto.getAction(), currentAdminId(), request.getRemoteAddr());
        return Result.ok();
    }

    @Operation(summary = "标记纠错结果", description = "1-已修正，2-不采纳；仅题目纠错评论可标记")
    @ApiResponse(responseCode = "200", description = "标记成功")
    @Idempotent
    @PostMapping("/comments/{id}/correction")
    public Result<Void> markCorrection(
            @Parameter(description = "评论 ID", required = true) @PathVariable Long id,
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest,
            @Valid @RequestBody CorrectionMarkDTO dto,
            HttpServletRequest request) {
        commentService.markCorrection(id, dto.getCorrectionStatus(), currentAdminId(),
                request.getRemoteAddr());
        return Result.ok();
    }

    @Operation(summary = "待处理纠错聚合", description = "按题目聚合，待处理数倒序")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @GetMapping("/corrections")
    public Result<PageResult<CorrectionGroupVO>> corrections(
            @Parameter(description = "页码，从 1 开始") @RequestParam(required = false) Integer pageNo,
            @Parameter(description = "每页条数，最大 50") @RequestParam(required = false)
            Integer pageSize) {
        return Result.ok(commentService.pageCorrections(pageNo, pageSize));
    }

    private Long currentAdminId() {
        LoginUser loginUser = currentUserProvider.getLoginUser();
        if (loginUser == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED.getCode(), "未登录");
        }
        return loginUser.id();
    }
}
