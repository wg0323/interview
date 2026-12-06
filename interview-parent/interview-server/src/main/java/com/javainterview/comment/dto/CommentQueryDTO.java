package com.javainterview.comment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * C 端评论列表查询参数。
 */
@Schema(description = "评论列表查询参数")
@Data
public class CommentQueryDTO {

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

    @Schema(description = "页码，从 1 开始", example = "1")
    private Integer pageNo;

    @Schema(description = "每页条数，最大 50", example = "10")
    private Integer pageSize;
}
