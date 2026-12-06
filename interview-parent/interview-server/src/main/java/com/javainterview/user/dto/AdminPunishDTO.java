package com.javainterview.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 后台用户处罚参数。
 */
@Schema(description = "后台用户处罚参数")
@Data
public class AdminPunishDTO {

    @Schema(description = "处罚类型：warn / mute7 / mute30 / muteForever / ban / unban",
            requiredMode = Schema.RequiredMode.REQUIRED, example = "mute7")
    @NotBlank(message = "处罚类型不能为空")
    @Pattern(regexp = "warn|mute7|mute30|muteForever|ban|unban", message = "处罚类型不合法")
    private String type;

    @Schema(description = "处罚说明，最多 255 字", example = "多次发布广告")
    @Size(max = 255, message = "处罚说明最多 255 个字符")
    private String reason;
}
