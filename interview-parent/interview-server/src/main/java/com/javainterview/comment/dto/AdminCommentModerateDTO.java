package com.javainterview.comment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 后台评论审核动作。
 */
@Schema(description = "后台评论审核动作")
@Data
public class AdminCommentModerateDTO {

    @Schema(description = "动作：approve-通过，delete-删除，risk-通过并标记风险提示",
            requiredMode = Schema.RequiredMode.REQUIRED, example = "approve")
    @NotBlank(message = "审核动作不能为空")
    @Pattern(regexp = "approve|delete|risk", message = "动作取值为 approve、delete、risk")
    private String action;
}
