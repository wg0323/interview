package com.javainterview.content.controller;

import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.response.PageResult;
import com.javainterview.common.response.Result;
import com.javainterview.content.dto.SensitiveWordSaveDTO;
import com.javainterview.content.service.AdminSensitiveWordService;
import com.javainterview.content.vo.SensitiveWordItemVO;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台敏感词维护，改动后立即生效。
 */
@Tag(name = "后台敏感词", description = "敏感词查询、新增、停用与删除")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
@RestController
@RequestMapping("/api/admin/sensitive-words")
@RequiredArgsConstructor
public class AdminSensitiveWordController {

    private final AdminSensitiveWordService adminSensitiveWordService;
    private final CurrentUserProvider currentUserProvider;

    @Operation(summary = "分页查询敏感词", description = "支持关键词与状态筛选")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @GetMapping
    public Result<PageResult<SensitiveWordItemVO>> page(
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "状态：0-停用，1-启用") @RequestParam(required = false)
            Integer status,
            @Parameter(description = "页码，从 1 开始") @RequestParam(required = false) Integer pageNo,
            @Parameter(description = "每页条数，最大 50") @RequestParam(required = false)
            Integer pageSize) {
        return Result.ok(adminSensitiveWordService.page(keyword, status, pageNo, pageSize));
    }

    @Operation(summary = "新增敏感词", description = "同名敏感词拒绝；命中后内容转人工待审")
    @ApiResponse(responseCode = "200", description = "新增成功，返回 ID")
    @ApiResponse(responseCode = "400", description = "敏感词已存在")
    @Idempotent
    @PostMapping
    public Result<Long> create(
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest,
            @Valid @RequestBody SensitiveWordSaveDTO dto,
            HttpServletRequest request) {
        return Result.ok(adminSensitiveWordService.create(dto, currentAdminId(),
                request.getRemoteAddr()));
    }

    @Operation(summary = "编辑敏感词", description = "可改词或启停；改动立即刷新词库快照")
    @ApiResponse(responseCode = "200", description = "编辑成功")
    @Idempotent
    @PutMapping("/{id}")
    public Result<Void> update(
            @Parameter(description = "敏感词 ID", required = true) @PathVariable Long id,
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest,
            @Valid @RequestBody SensitiveWordSaveDTO dto,
            HttpServletRequest request) {
        adminSensitiveWordService.update(id, dto, currentAdminId(), request.getRemoteAddr());
        return Result.ok();
    }

    @Operation(summary = "删除敏感词", description = "物理删除，可重新添加同名词")
    @ApiResponse(responseCode = "200", description = "删除成功")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "敏感词 ID", required = true) @PathVariable Long id,
            HttpServletRequest request) {
        adminSensitiveWordService.delete(id, currentAdminId(), request.getRemoteAddr());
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
