package com.javainterview.storage.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 预签名上传参数。
 */
@Schema(description = "预签名上传参数")
@Data
public class PresignDTO {

    @Schema(description = "文件 MIME 类型", example = "image/jpeg")
    @NotBlank(message = "contentType 不能为空")
    @Pattern(regexp = "image/(jpeg|png|webp)", message = "仅支持 jpeg/png/webp 图片")
    private String contentType;
}
