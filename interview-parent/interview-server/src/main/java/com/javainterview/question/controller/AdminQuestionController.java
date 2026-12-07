package com.javainterview.question.controller;

import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.response.PageResult;
import com.javainterview.common.response.Result;
import com.javainterview.framework.config.OpenApiConfig;
import com.javainterview.framework.security.CurrentUserProvider;
import com.javainterview.framework.security.LoginUser;
import com.javainterview.framework.security.idempotent.Idempotent;
import com.javainterview.framework.security.idempotent.IdempotencyHeaders;
import com.javainterview.question.dto.AdminQuestionQueryDTO;
import com.javainterview.question.dto.QuestionReviewDTO;
import com.javainterview.question.dto.QuestionSaveDTO;
import com.javainterview.question.service.QuestionService;
import com.javainterview.question.vo.AdminQuestionDetailVO;
import com.javainterview.question.vo.AdminQuestionListItemVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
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
 * 后台题目管理。
 */
@Tag(name = "后台题目管理", description = "题目 CRUD、上下架、答案与标签维护")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
@RestController
@RequestMapping("/api/admin/questions")
@RequiredArgsConstructor
public class AdminQuestionController {

    private final QuestionService questionService;
    private final CurrentUserProvider currentUserProvider;

    @Operation(summary = "分页查询题目",
            description = "支持分类、状态、难度、题型筛选；标题仅前缀匹配且不允许 % 与 _，全文检索走 ES")
    @ApiResponse(responseCode = "200", description = "查询成功，返回分页数据")
    @GetMapping
    public Result<PageResult<AdminQuestionListItemVO>> page(
            @ParameterObject AdminQuestionQueryDTO query) {
        return Result.ok(questionService.pageAdmin(query));
    }

    @Operation(summary = "查询题目详情", description = "含 Markdown 答案、标签与来源信息")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @ApiResponse(responseCode = "404", description = "题目不存在")
    @GetMapping("/{id}")
    public Result<AdminQuestionDetailVO> detail(
            @Parameter(description = "题目 ID", required = true) @PathVariable Long id) {
        return Result.ok(questionService.getAdminDetail(id));
    }

    @Operation(summary = "新增题目", description = "同时写入答案、标签与搜索 Outbox；状态 1 表示直接发布")
    @ApiResponse(responseCode = "200", description = "新增成功；同 key 重放返回首次结果")
    @Idempotent
    @PostMapping
    public Result<AdminQuestionDetailVO> create(
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest,
            @Valid @RequestBody QuestionSaveDTO dto) {
        return Result.ok(questionService.create(dto));
    }

    @Operation(summary = "编辑题目", description = "全量更新题目、答案与标签，并刷新搜索 Outbox")
    @ApiResponse(responseCode = "200", description = "更新成功；同 key 重放返回首次结果")
    @ApiResponse(responseCode = "404", description = "题目不存在")
    @Idempotent
    @PutMapping("/{id}")
    public Result<AdminQuestionDetailVO> update(
            @Parameter(description = "题目 ID", required = true) @PathVariable Long id,
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest,
            @Valid @RequestBody QuestionSaveDTO dto) {
        return Result.ok(questionService.update(id, dto));
    }

    @Operation(summary = "删除题目", description = "逻辑删除，并写入搜索删除 Outbox")
    @ApiResponse(responseCode = "200", description = "删除成功")
    @ApiResponse(responseCode = "404", description = "题目不存在")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "题目 ID", required = true) @PathVariable Long id) {
        questionService.delete(id);
        return Result.ok();
    }

    @Operation(summary = "内容校对标注", description = "1-通过，2-存疑；写校对人与时间，动作写审计")
    @ApiResponse(responseCode = "200", description = "标注成功")
    @ApiResponse(responseCode = "404", description = "题目不存在")
    @Idempotent
    @PostMapping("/{id}/review")
    public Result<Void> review(
            @Parameter(description = "题目 ID", required = true) @PathVariable Long id,
            @Parameter(description = IdempotencyHeaders.KEY_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.KEY, required = false) String idempotencyKey,
            @Parameter(description = IdempotencyHeaders.DIGEST_DESCRIPTION, required = true)
            @RequestHeader(value = IdempotencyHeaders.DIGEST, required = false) String contentDigest,
            @Valid @RequestBody QuestionReviewDTO dto,
            HttpServletRequest request) {
        LoginUser loginUser = currentUserProvider.getLoginUser();
        if (loginUser == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED.getCode(), "未登录");
        }
        questionService.review(id, dto.getStatus(), dto.getNote(), loginUser.id(),
                request.getRemoteAddr());
        return Result.ok();
    }
}
