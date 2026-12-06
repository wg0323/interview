package com.javainterview.admin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理员基本信息。
 */
@Schema(description = "管理员信息")
@Data
public class AdminUserVO {

    @Schema(description = "管理员 ID（字符串形式，防 JS 精度丢失）", type = "string", example = "1")
    private Long id;

    @Schema(description = "管理员账号", example = "admin")
    private String username;
}
