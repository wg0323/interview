package com.javainterview.question.controller;

import com.javainterview.common.response.Result;
import com.javainterview.question.service.TagService;
import com.javainterview.question.vo.TagVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * C 端标签选项，题库筛选与面经发布复用。
 */
@Tag(name = "小程序标签", description = "标签选项查询，免登录")
@RestController
@RequestMapping("/api/app/tags")
@RequiredArgsConstructor
public class AppTagController {

    private final TagService tagService;

    @Operation(summary = "查询全部标签", description = "按标签名升序返回，免登录")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @GetMapping
    public Result<List<TagVO>> list() {
        return Result.ok(tagService.listAll());
    }
}
