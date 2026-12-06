package com.javainterview.experience.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 驳回面经参数。
 */
@Schema(description = "驳回面经参数")
@Data
public class ExperienceRejectDTO {

    @Schema(description = "驳回原因，会展示给作者", example = "正文包含公司机密信息")
    @NotBlank(message = "驳回原因不能为空")
    @Size(max = 255, message = "驳回原因最多 255 个字符")
    private String reason;
}
