package com.javainterview.report.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 举报处置参数。
 */
@Schema(description = "举报处置参数")
@Data
public class ReportHandleDTO {

    @Schema(description = "动作：dispose-已处置，reject-驳回",
            requiredMode = Schema.RequiredMode.REQUIRED, example = "dispose")
    @NotBlank(message = "处置动作不能为空")
    @Pattern(regexp = "dispose|reject", message = "动作取值为 dispose、reject")
    private String action;

    @Schema(description = "可选处罚：warn-警告，mute7/mute30/muteForever-禁言，ban-封禁，unban-解封",
            example = "mute7")
    @Pattern(regexp = "warn|mute7|mute30|muteForever|ban|unban",
            message = "处罚类型不合法")
    private String punishType;

    @Schema(description = "处罚说明，最多 255 字", example = "多次发布人身攻击")
    @Size(max = 255, message = "处罚说明最多 255 个字符")
    private String punishReason;

    @Schema(description = "是否同时隐藏被举报内容", example = "true")
    private Boolean hideTarget;
}
