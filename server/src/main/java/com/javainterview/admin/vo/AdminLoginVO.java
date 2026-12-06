package com.javainterview.admin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理员登录结果。
 */
@Schema(description = "管理员登录结果")
@Data
public class AdminLoginVO {

    @Schema(description = "访问令牌，请求头 Authorization: Bearer {token}", example = "eyJhbGciOiJIUzI1NiJ9...")
    private String accessToken;

    @Schema(description = "有效期（秒）", example = "43200")
    private Integer expiresIn;

    @Schema(description = "管理员信息")
    private AdminUserVO admin;
}
