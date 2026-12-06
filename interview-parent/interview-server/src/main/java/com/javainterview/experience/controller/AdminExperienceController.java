package com.javainterview.experience.controller;

import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.response.PageResult;
import com.javainterview.common.response.Result;
import com.javainterview.experience.dto.AdminExperienceQueryDTO;
import com.javainterview.experience.dto.ExperienceRejectDTO;
import com.javainterview.experience.service.ExperienceService;
import com.javainterview.experience.vo.AdminExperienceDetailVO;
import com.javainterview.experience.vo.AdminExperienceListItemVO;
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
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台面经审核：列表、详情、通过、驳回与下架，动作写审计日志。
 */
@Tag(name = "后台面经审核", description = "面经审核队列与处置")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
@RestController
@RequestMapping("/api/admin/experiences")
@RequiredArgsConstructor
public class AdminExperienceController {

    private final ExperienceService experienceService;
    private final CurrentUserProvider currentUserProvider;

    @Operation(summary = "分页查询面经", description = "按状态筛选，默认按提交时间倒序")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @GetMapping
    public Result<PageResult<AdminExperienceListItemVO>> page(
            @ParameterObject AdminExperienceQueryDTO query) {
        return Result.ok(experienceService.pageAdmin(query));
    }

    @Operation(summary = "查询面经详情", description = "含真实公司、正文、引用题、补充题与作者手机号后四位")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @ApiResponse(responseCode = "404", description = "面经不存在")
    @GetMapping("/{id}")
    public Result<AdminExperienceDetailVO> detail(
            @Parameter(description = "面经 ID", required = true) @PathVariable Long id) {
        return Result.ok(experienceService.getAdminDetail(id));
    }

    @Operation(summary = "审核通过", description = "待审 -> 发布，写 ES 同步与审计日志")
    @ApiResponse(responseCode = "200", description = "审核通过")
    @Idempotent
    @PostMapping("/{id}/approve")
    public Result<Void> approve(
            @Parameter(description = "面经 ID", required = true) @PathVariable Long id,
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest,
            HttpServletRequest request) {
        experienceService.approve(id, currentAdminId(), request.getRemoteAddr());
        return Result.ok();
    }

    @Operation(summary = "驳回面经", description = "待审 -> 驳回，原因展示给作者")
    @ApiResponse(responseCode = "200", description = "驳回成功")
    @ApiResponse(responseCode = "400", description = "驳回原因不合法")
    @Idempotent
    @PostMapping("/{id}/reject")
    public Result<Void> reject(
            @Parameter(description = "面经 ID", required = true) @PathVariable Long id,
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest,
            @Valid @RequestBody ExperienceRejectDTO dto,
            HttpServletRequest request) {
        experienceService.reject(id, dto.getReason(), currentAdminId(), request.getRemoteAddr());
        return Result.ok();
    }

    @Operation(summary = "下架面经", description = "发布 -> 下架，写 ES 删除与审计日志")
    @ApiResponse(responseCode = "200", description = "下架成功")
    @Idempotent
    @PostMapping("/{id}/offline")
    public Result<Void> offline(
            @Parameter(description = "面经 ID", required = true) @PathVariable Long id,
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest,
            HttpServletRequest request) {
        experienceService.offline(id, currentAdminId(), request.getRemoteAddr());
        return Result.ok();
    }

    private Long currentAdminId() {
        LoginUser loginUser = currentUserProvider.getLoginUser();
        if (loginUser == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED.getCode(), "未登录");
        }
        return loginUser.id();
    }
}
