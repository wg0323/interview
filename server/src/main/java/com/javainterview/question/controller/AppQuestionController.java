package com.javainterview.question.controller;

import com.javainterview.common.response.PageResult;
import com.javainterview.common.response.Result;
import com.javainterview.question.dto.AppQuestionQueryDTO;
import com.javainterview.question.service.QuestionService;
import com.javainterview.question.vo.AppQuestionDetailVO;
import com.javainterview.question.vo.AppQuestionListItemVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * C 端题库入口，浏览无需登录。
 */
@Tag(name = "题库题目", description = "题目列表、筛选与详情，仅返回已发布题目")
@RestController
@RequestMapping("/api/app/questions")
@RequiredArgsConstructor
public class AppQuestionController {

    private final QuestionService questionService;

    @Operation(summary = "分页查询题目",
            description = "支持分类、标签、难度、题型筛选；默认按导入顺序，latest 按更新时间倒序")
    @ApiResponse(responseCode = "200", description = "查询成功，返回分页数据")
    @GetMapping
    public Result<PageResult<AppQuestionListItemVO>> page(@ParameterObject AppQuestionQueryDTO query) {
        return Result.ok(questionService.pageApp(query));
    }

    @Operation(summary = "查询题目详情", description = "返回 Markdown 参考答案；草稿与下架题目不可见")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @ApiResponse(responseCode = "404", description = "题目不存在或已下架")
    @GetMapping("/{id}")
    public Result<AppQuestionDetailVO> detail(
            @Parameter(description = "题目 ID", required = true) @PathVariable Long id) {
        return Result.ok(questionService.getAppDetail(id));
    }
}
