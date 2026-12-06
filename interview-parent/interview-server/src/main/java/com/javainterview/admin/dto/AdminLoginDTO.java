package com.javainterview.admin.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理员登录参数。
 */
@Schema(description = "管理员登录参数")
@Data
public class AdminLoginDTO {

    @Schema(description = "管理员账号", example = "admin")
    @NotBlank(message = "账号不能为空")
    @Size(max = 32, message = "账号过长")
    private String username;

    @Schema(description = "登录密码", example = "123456")
    @NotBlank(message = "密码不能为空")
    @Size(max = 64, message = "密码过长")
    private String password;
}
