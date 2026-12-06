package com.javainterview.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 小程序静默登录参数。
 */
@Schema(description = "小程序登录参数")
@Data
public class AppLoginDTO {

    @Schema(description = "wx.login 返回的临时 code", example = "mock-login-code")
    @NotBlank(message = "登录 code 不能为空")
    @Size(max = 256, message = "登录 code 过长")
    private String code;
}
