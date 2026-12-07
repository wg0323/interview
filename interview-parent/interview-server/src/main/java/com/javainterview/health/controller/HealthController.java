package com.javainterview.health.controller;

import com.javainterview.common.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 健康检查：发布脚本与负载均衡探活使用，不暴露内部细节。
 */
@Tag(name = "健康检查", description = "进程与数据库连通性探活")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class HealthController {

    private final JdbcTemplate jdbcTemplate;

    @Operation(summary = "健康检查", description = "数据库可查询则返回 UP；否则异常由全局处理器转 500")
    @ApiResponse(responseCode = "200", description = "服务可用")
    @ApiResponse(responseCode = "500", description = "数据库不可用")
    @GetMapping("/health")
    public Result<Map<String, String>> health() {
        jdbcTemplate.queryForObject("SELECT 1", Integer.class);
        return Result.ok(Map.of("status", "UP"));
    }
}
