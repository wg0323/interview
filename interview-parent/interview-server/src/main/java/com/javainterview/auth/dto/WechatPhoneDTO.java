package com.javainterview.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 微信手机号快速验证组件的 code。
 */
@Schema(description = "微信手机号绑定参数")
@Data
public class WechatPhoneDTO {

    @Schema(description = "getPhoneNumber 返回的 code", example = "mock-phone-code")
    @NotBlank(message = "手机号 code 不能为空")
    @Size(max = 256, message = "手机号 code 过长")
    private String code;
}
