package com.javainterview.storage.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 头像绑定参数。
 */
@Schema(description = "头像绑定参数")
@Data
public class AvatarBindDTO {

    @Schema(description = "预签名上传返回的对象 key", example = "avatar/123/uuid.jpg")
    @NotBlank(message = "objectKey 不能为空")
    @Size(max = 256, message = "objectKey 最多 256 个字符")
    private String objectKey;
}
