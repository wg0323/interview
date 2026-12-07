package com.javainterview.storage.controller;

import com.javainterview.common.response.Result;
import com.javainterview.framework.config.OpenApiConfig;
import com.javainterview.framework.security.idempotent.Idempotent;
import com.javainterview.framework.security.idempotent.IdempotencyHeaders;
import com.javainterview.storage.dto.PresignDTO;
import com.javainterview.storage.service.StorageService;
import com.javainterview.storage.util.StorageKeyUtils;
import com.javainterview.storage.vo.PresignResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台图片预签名：分类图、题目答案图等运营素材。
 */
@Tag(name = "后台上传", description = "分类图与答案图片预签名上传")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
@RestController
@RequestMapping("/api/admin/storage")
@RequiredArgsConstructor
public class AdminStorageController {

    private final StorageService storageService;

    @Operation(summary = "分类图预签名上传地址", description = "返回 MinIO 预签名 PUT 地址，10 分钟内有效")
    @ApiResponse(responseCode = "200", description = "生成成功")
    @ApiResponse(responseCode = "400", description = "文件类型不合法")
    @Idempotent
    @PostMapping("/category/presign")
    public Result<PresignResultVO> presignCategoryImage(
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest,
            @Valid @RequestBody PresignDTO dto) {
        String objectKey = "category/" + StorageKeyUtils.uuid()
                + "." + StorageKeyUtils.extensionOf(dto.getContentType());
        return Result.ok(storageService.presignPut(
                objectKey, dto.getContentType(), Duration.ofMinutes(10)));
    }

    @Operation(summary = "答案图片预签名上传地址", description = "题目答案 Markdown 内嵌图片，10 分钟内有效")
    @ApiResponse(responseCode = "200", description = "生成成功")
    @ApiResponse(responseCode = "400", description = "文件类型不合法")
    @Idempotent
    @PostMapping("/images/presign")
    public Result<PresignResultVO> presignAnswerImage(
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest,
            @Valid @RequestBody PresignDTO dto) {
        String objectKey = "images/" + StorageKeyUtils.uuid()
                + "." + StorageKeyUtils.extensionOf(dto.getContentType());
        return Result.ok(storageService.presignPut(
                objectKey, dto.getContentType(), Duration.ofMinutes(10)));
    }
}
