package com.javainterview.search.controller;

import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.response.PageResult;
import com.javainterview.common.response.Result;
import com.javainterview.search.service.SearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * C 端搜索入口，浏览无需登录；ES 不可用时返回 503。
 */
@Tag(name = "小程序搜索", description = "按关键词搜索题目与面经，返回高亮片段")
@RestController
@RequestMapping("/api/app/search")
@RequiredArgsConstructor
public class AppSearchController {

    private final SearchService searchService;

    @Operation(summary = "搜索题目或面经",
            description = "type=question|experience；ES 不可用时返回 503，不回退 LIKE 查询")
    @ApiResponse(responseCode = "200", description = "搜索成功")
    @ApiResponse(responseCode = "400", description = "关键词或类型不合法")
    @ApiResponse(responseCode = "503", description = "搜索服务暂不可用")
    @GetMapping
    public Result<PageResult<?>> search(
            @Parameter(description = "搜索关键词，1~50 个字符", required = true)
            @RequestParam String keyword,
            @Parameter(description = "搜索类型：question-题目，experience-面经", required = true)
            @RequestParam String type,
            @Parameter(description = "页码，从 1 开始")
            @RequestParam(required = false) Integer pageNo,
            @Parameter(description = "每页条数，最大 50")
            @RequestParam(required = false) Integer pageSize) {
        if ("question".equalsIgnoreCase(type)) {
            return Result.ok(searchService.searchQuestions(keyword, pageNo, pageSize));
        }
        if ("experience".equalsIgnoreCase(type)) {
            return Result.ok(searchService.searchExperiences(keyword, pageNo, pageSize));
        }
        throw new BizException(ErrorCode.BAD_REQUEST.getCode(),
                "type 取值为 question 或 experience");
    }
}
