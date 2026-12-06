package com.javainterview.category.controller;

import com.javainterview.category.service.CategoryService;
import com.javainterview.category.vo.AppCategoryVO;
import com.javainterview.common.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * C 端分类入口，浏览无需登录。
 */
@Tag(name = "题库分类", description = "分类图宫格与分类详情页，C 端不返回题量")
@RestController
@RequestMapping("/api/app/categories")
@RequiredArgsConstructor
public class AppCategoryController {

    private final CategoryService categoryService;

    @Operation(summary = "查询分类列表",
            description = "scope=home 返回排序前 6 个上线分类；scope=all 返回上线与即将上线分类")
    @ApiResponse(responseCode = "200", description = "查询成功，按 sort 升序返回")
    @GetMapping
    public Result<List<AppCategoryVO>> list(
            @Parameter(description = "查询范围：home-首页，all-分类详情页", required = false)
            @RequestParam(required = false, defaultValue = "home") String scope) {
        return Result.ok(categoryService.listApp(scope));
    }
}
