package com.javainterview.experience.controller;

import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.response.PageResult;
import com.javainterview.common.response.Result;
import com.javainterview.experience.dto.MyExperienceQueryDTO;
import com.javainterview.experience.service.ExperienceService;
import com.javainterview.experience.vo.MyExperienceItemVO;
import com.javainterview.framework.config.OpenApiConfig;
import com.javainterview.framework.security.CurrentUserProvider;
import com.javainterview.framework.security.LoginUser;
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
 * 我的面经：按审核状态筛选，含驳回原因。
 */
@Tag(name = "小程序我的面经", description = "查询本人发布的面经及审核状态")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME)
@RestController
@RequestMapping("/api/app/me/experiences")
@RequiredArgsConstructor
public class AppMyExperienceController {

    private final ExperienceService experienceService;
    private final CurrentUserProvider currentUserProvider;

    @Operation(summary = "分页查询我的面经", description = "支持按状态筛选，驳回项返回原因")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @GetMapping
    public Result<PageResult<MyExperienceItemVO>> page(
            @ParameterObject MyExperienceQueryDTO query) {
        LoginUser loginUser = currentUserProvider.getLoginUser();
        if (loginUser == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED.getCode(), "未登录");
        }
        return Result.ok(experienceService.pageMine(loginUser.id(), query));
    }
}
