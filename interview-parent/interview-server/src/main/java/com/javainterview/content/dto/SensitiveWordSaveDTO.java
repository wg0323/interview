package com.javainterview.content.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 敏感词新增/编辑参数。
 */
@Schema(description = "敏感词新增/编辑参数")
@Data
public class SensitiveWordSaveDTO {

    @Schema(description = "敏感词", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "违规词")
    @NotBlank(message = "敏感词不能为空")
    @Size(max = 64, message = "敏感词最多 64 个字符")
    private String word;

    @Schema(description = "状态：0-停用，1-启用", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "1")
    @NotNull(message = "状态不能为空")
    @Min(value = 0, message = "状态取值 0、1")
    @Max(value = 1, message = "状态取值 0、1")
    private Integer status;
}
