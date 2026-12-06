package com.javainterview.comment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 发表评论或纠错参数。
 */
@Schema(description = "发表评论或纠错参数")
@Data
public class CommentCreateDTO {

    @Schema(description = "目标类型：1-题目，2-面经", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "1")
    @NotNull(message = "目标类型不能为空")
    @Min(value = 1, message = "目标类型取值 1、2")
    @Max(value = 2, message = "目标类型取值 1、2")
    private Integer targetType;

    @Schema(description = "目标 ID", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "2129394915893608450")
    @NotNull(message = "目标 ID 不能为空")
    private Long targetId;

    @Schema(description = "评论内容，最多 1000 字", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "这里的扩容阈值写错了，应该是 0.75")
    @NotBlank(message = "评论内容不能为空")
    @Size(max = 1000, message = "评论最多 1000 个字符")
    private String content;

    @Schema(description = "回复的评论 ID，一级评论不传", example = "2129394915893608451")
    private Long parentId;

    @Schema(description = "纠错类型：1-答案错误，2-内容过时，3-补充，4-其他；题目评论必填",
            example = "1")
    private Integer correctionType;
}
