package com.javainterview.report.controller;

import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.response.PageResult;
import com.javainterview.common.response.Result;
import com.javainterview.framework.config.OpenApiConfig;
import com.javainterview.framework.security.CurrentUserProvider;
import com.javainterview.framework.security.LoginUser;
import com.javainterview.framework.security.idempotent.Idempotent;
import com.javainterview.framework.security.idempotent.IdempotencyHeaders;
import com.javainterview.report.dto.AdminReportQueryDTO;
import com.javainterview.report.dto.ReportHandleDTO;
import com.javainterview.report.service.ReportService;
import com.javainterview.report.vo.ReportItemVO;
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
 * 后台举报处置：列表与处置（可同时处罚、隐藏内容）。
 */
@Tag(name = "后台举报", description = "举报列表与处置")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
@RestController
@RequestMapping("/api/admin/reports")
@RequiredArgsConstructor
public class AdminReportController {

    private final ReportService reportService;
    private final CurrentUserProvider currentUserProvider;

    @Operation(summary = "分页查询举报", description = "默认按提交时间倒序，含内容快照")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @GetMapping
    public Result<PageResult<ReportItemVO>> page(@ParameterObject AdminReportQueryDTO query) {
        return Result.ok(reportService.pageAdmin(query));
    }

    @Operation(summary = "处置举报",
            description = "dispose/reject；可同时 hideTarget 与处罚作者，结果通知举报人")
    @ApiResponse(responseCode = "200", description = "处置成功")
    @ApiResponse(responseCode = "400", description = "举报已处理或参数不合法")
    @Idempotent
    @PostMapping("/{id}/handle")
    public Result<Void> handle(
            @Parameter(description = "举报 ID", required = true) @PathVariable Long id,
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest,
            @Valid @RequestBody ReportHandleDTO dto,
            HttpServletRequest request) {
        LoginUser loginUser = currentUserProvider.getLoginUser();
        if (loginUser == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED.getCode(), "未登录");
        }
        reportService.handle(id, dto, loginUser.id(), request.getRemoteAddr());
        return Result.ok();
    }
}
