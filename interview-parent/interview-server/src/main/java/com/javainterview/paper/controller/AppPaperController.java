package com.javainterview.paper.controller;

import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.response.Result;
import com.javainterview.framework.config.OpenApiConfig;
import com.javainterview.framework.security.CurrentUserProvider;
import com.javainterview.framework.security.LoginUser;
import com.javainterview.framework.security.idempotent.Idempotent;
import com.javainterview.framework.security.idempotent.IdempotencyHeaders;
import com.javainterview.paper.dto.PaperCreateDTO;
import com.javainterview.paper.service.PaperService;
import com.javainterview.paper.vo.PaperVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 小程序题单：生成需登录，详情可分享免登录查看。
 */
@Tag(name = "小程序题单", description = "随机生成题单与查看题单详情")
@RestController
@RequestMapping("/api/app/papers")
@RequiredArgsConstructor
public class AppPaperController {

    private final PaperService paperService;
    private final CurrentUserProvider currentUserProvider;

    @Operation(summary = "生成题单",
            description = "按分类与数量随机抽题并快照落库；同一用户每小时最多 10 次")
    @ApiResponse(responseCode = "200", description = "生成成功，返回题单内容与覆盖/题量标记")
    @ApiResponse(responseCode = "400", description = "分类或数量不合法")
    @ApiResponse(responseCode = "429", description = "生成过于频繁")
    @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
    @Idempotent
    @PostMapping
    public Result<PaperVO> generate(
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest,
            @Valid @RequestBody PaperCreateDTO dto) {
        LoginUser loginUser = currentUserProvider.getLoginUser();
        if (loginUser == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED.getCode(), "未登录");
        }
        return Result.ok(paperService.generate(dto, loginUser.id()));
    }

    @Operation(summary = "查询题单详情",
            description = "分享卡片可直接打开，无需登录；题目已下架的条目标记 offline")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @ApiResponse(responseCode = "404", description = "题单不存在")
    @GetMapping("/{id}")
    public Result<PaperVO> detail(
            @Parameter(description = "题单 ID", required = true) @PathVariable Long id) {
        return Result.ok(paperService.getDetail(id));
    }
}
