package com.javainterview.question.controller;

import com.javainterview.common.response.Result;
import com.javainterview.framework.config.OpenApiConfig;
import com.javainterview.question.service.TagService;
import com.javainterview.question.vo.TagVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台标签选项，供题目编辑选择标签。
 */
@Tag(name = "后台标签", description = "标签选项查询，M1 不做标签维护")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
@RestController
@RequestMapping("/api/admin/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @Operation(summary = "查询全部标签", description = "按标签名升序返回")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @GetMapping
    public Result<List<TagVO>> list() {
        return Result.ok(tagService.listAll());
    }
}
