package com.javainterview.audit.controller;

import com.javainterview.audit.dto.AdminAuditLogQueryDTO;
import com.javainterview.audit.service.AuditLogService;
import com.javainterview.audit.vo.AuditLogItemVO;
import com.javainterview.common.response.PageResult;
import com.javainterview.common.response.Result;
import com.javainterview.framework.config.OpenApiConfig;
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
 * 后台操作日志查询。
 */
@Tag(name = "后台操作日志", description = "审核、处置、处罚等管理动作留痕查询")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
@RestController
@RequestMapping("/api/admin/audit-logs")
@RequiredArgsConstructor
public class AdminAuditLogController {

    private final AuditLogService auditLogService;

    @Operation(summary = "分页查询操作日志", description = "按管理员、动作、目标类型与目标 ID 筛选")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @GetMapping
    public Result<PageResult<AuditLogItemVO>> page(
            @ParameterObject AdminAuditLogQueryDTO query) {
        return Result.ok(auditLogService.page(query));
    }
}
