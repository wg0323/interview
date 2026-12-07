package com.javainterview.importer.controller;

import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.response.Result;
import com.javainterview.framework.config.OpenApiConfig;
import com.javainterview.framework.security.CurrentUserProvider;
import com.javainterview.framework.security.LoginUser;
import com.javainterview.importer.service.AdminImportService;
import com.javainterview.importer.vo.ImportCommitVO;
import com.javainterview.importer.vo.ImportPreviewVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 后台题库导入：Markdown 预览与提交。提交按 source_question_id upsert，重复导入幂等。
 */
@Tag(name = "后台题库导入", description = "Markdown 解析预览与幂等导入")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
@RestController
@RequestMapping("/api/admin/imports")
@RequiredArgsConstructor
public class AdminImportController {

    private final AdminImportService adminImportService;
    private final CurrentUserProvider currentUserProvider;

    @Operation(summary = "预览导入", description = "只解析 Markdown，不写库；返回题数、已存在数、本地图片引用数")
    @ApiResponse(responseCode = "200", description = "解析成功")
    @ApiResponse(responseCode = "400", description = "文件类型或大小不合法")
    @PostMapping(value = "/preview", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<ImportPreviewVO> preview(
            @Parameter(description = "题库 Markdown 文件", required = true)
            @RequestPart("file") MultipartFile file) {
        return Result.ok(adminImportService.preview(file));
    }

    @Operation(summary = "提交导入",
            description = "分类必须存在；本地图片引用会拒绝；按 source_question_id 幂等 upsert，写 import_log 与审计")
    @ApiResponse(responseCode = "200", description = "导入完成，返回成功/失败题数")
    @ApiResponse(responseCode = "400", description = "分类不存在、含本地图片或文件不合法")
    @PostMapping(value = "/commit", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<ImportCommitVO> commit(
            @Parameter(description = "题库 Markdown 文件", required = true)
            @RequestPart("file") MultipartFile file,
            HttpServletRequest request) {
        LoginUser loginUser = currentUserProvider.getLoginUser();
        if (loginUser == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED.getCode(), "未登录");
        }
        return Result.ok(adminImportService.commit(file, loginUser.id(),
                request.getRemoteAddr()));
    }
}
