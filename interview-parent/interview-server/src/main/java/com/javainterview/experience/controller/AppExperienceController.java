package com.javainterview.experience.controller;

import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.response.PageResult;
import com.javainterview.common.response.Result;
import com.javainterview.experience.dto.ExperienceQueryDTO;
import com.javainterview.experience.dto.ExperienceSaveDTO;
import com.javainterview.experience.service.ExperienceService;
import com.javainterview.experience.vo.ExperienceDetailVO;
import com.javainterview.experience.vo.ExperienceLikeVO;
import com.javainterview.experience.vo.ExperienceListItemVO;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 小程序面经：浏览免登录，发布/编辑/删除/点赞需登录。
 */
@Tag(name = "小程序面经", description = "面经列表、详情、发布、编辑、删除与点赞")
@RestController
@RequestMapping("/api/app/experiences")
@RequiredArgsConstructor
public class AppExperienceController {

    private final ExperienceService experienceService;
    private final CurrentUserProvider currentUserProvider;

    @Operation(summary = "分页查询面经",
            description = "仅返回已发布面经；支持最新/热门排序与标签筛选，匿名公司展示为「匿名」")
    @ApiResponse(responseCode = "200", description = "查询成功，返回分页数据")
    @GetMapping
    public Result<PageResult<ExperienceListItemVO>> page(
            @ParameterObject ExperienceQueryDTO query) {
        return Result.ok(experienceService.pageApp(query));
    }

    @Operation(summary = "查询面经详情", description = "免登录；返回正文、标签、引用题目与点赞状态")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @ApiResponse(responseCode = "404", description = "面经不存在或已下架")
    @GetMapping("/{id}")
    public Result<ExperienceDetailVO> detail(
            @Parameter(description = "面经 ID", required = true) @PathVariable Long id) {
        LoginUser loginUser = currentUserProvider.getLoginUser();
        return Result.ok(experienceService.getAppDetail(id,
                loginUser == null ? null : loginUser.id()));
    }

    @Operation(summary = "发布面经",
            description = "需绑定手机号；提交后进入待审，补充题目标记为待入库")
    @ApiResponse(responseCode = "200", description = "发布成功，返回面经 ID")
    @ApiResponse(responseCode = "403", description = "未绑定手机号或账号被禁言")
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
    @Idempotent
    @PostMapping
    public Result<Long> create(
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest,
            @Valid @RequestBody ExperienceSaveDTO dto) {
        return Result.ok(experienceService.create(dto, currentUserId()));
    }

    @Operation(summary = "编辑面经", description = "仅本人且待审/驳回状态可编辑，编辑后重新进入待审")
    @ApiResponse(responseCode = "200", description = "编辑成功")
    @ApiResponse(responseCode = "403", description = "无权操作他人面经")
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
    @Idempotent
    @PutMapping("/{id}")
    public Result<Void> update(
            @Parameter(description = "面经 ID", required = true) @PathVariable Long id,
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest,
            @Valid @RequestBody ExperienceSaveDTO dto) {
        experienceService.update(id, dto, currentUserId());
        return Result.ok();
    }

    @Operation(summary = "删除面经", description = "仅本人；删除后从列表与搜索中移除")
    @ApiResponse(responseCode = "200", description = "删除成功")
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "面经 ID", required = true) @PathVariable Long id) {
        experienceService.delete(id, currentUserId());
        return Result.ok();
    }

    @Operation(summary = "点赞面经", description = "需登录；不能给自己的面经点赞，重复点赞幂等")
    @ApiResponse(responseCode = "200", description = "点赞成功，返回最新点赞数")
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
    @Idempotent
    @PostMapping("/{id}/like")
    public Result<ExperienceLikeVO> like(
            @Parameter(description = "面经 ID", required = true) @PathVariable Long id,
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest) {
        return Result.ok(experienceService.like(id, currentUserId()));
    }

    @Operation(summary = "取消点赞", description = "需登录；未点赞时幂等返回当前点赞数")
    @ApiResponse(responseCode = "200", description = "取消成功，返回最新点赞数")
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
    @DeleteMapping("/{id}/like")
    public Result<ExperienceLikeVO> unlike(
            @Parameter(description = "面经 ID", required = true) @PathVariable Long id) {
        return Result.ok(experienceService.unlike(id, currentUserId()));
    }

    private Long currentUserId() {
        LoginUser loginUser = currentUserProvider.getLoginUser();
        if (loginUser == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED.getCode(), "未登录");
        }
        return loginUser.id();
    }
}
