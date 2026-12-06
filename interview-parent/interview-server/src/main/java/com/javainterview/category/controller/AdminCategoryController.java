package com.javainterview.category.controller;

import com.javainterview.category.dto.CategorySaveDTO;
import com.javainterview.category.service.CategoryService;
import com.javainterview.category.vo.AdminCategoryVO;
import com.javainterview.common.response.Result;
import com.javainterview.framework.config.OpenApiConfig;
import com.javainterview.framework.security.idempotent.Idempotent;
import com.javainterview.framework.security.idempotent.IdempotencyHeaders;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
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
 * 后台分类管理。
 */
@Tag(name = "后台分类管理", description = "分类增删改查、排序与分类图地址维护")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {

    private final CategoryService categoryService;

    @Operation(summary = "查询全部分类", description = "含停用与即将上线分类，返回已发布题量")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @GetMapping
    public Result<List<AdminCategoryVO>> list() {
        return Result.ok(categoryService.listAdmin());
    }

    @Operation(summary = "新增分类", description = "分类名称唯一；成功后返回分类详情")
    @ApiResponse(responseCode = "200", description = "新增成功；同 key 重放返回首次结果")
    @Idempotent
    @PostMapping
    public Result<AdminCategoryVO> create(
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest,
            @Valid @RequestBody CategorySaveDTO dto) {
        return Result.ok(categoryService.create(dto));
    }

    @Operation(summary = "编辑分类", description = "全量更新名称、说明、分类图、排序与状态")
    @ApiResponse(responseCode = "200", description = "更新成功；同 key 重放返回首次结果")
    @Idempotent
    @PutMapping("/{id}")
    public Result<AdminCategoryVO> update(
            @Parameter(description = "分类 ID", required = true) @PathVariable Long id,
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest,
            @Valid @RequestBody CategorySaveDTO dto) {
        return Result.ok(categoryService.update(id, dto));
    }

    @Operation(summary = "删除分类", description = "分类下存在题目时禁止删除")
    @ApiResponse(responseCode = "200", description = "删除成功")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "分类 ID", required = true) @PathVariable Long id) {
        categoryService.delete(id);
        return Result.ok();
    }
}
