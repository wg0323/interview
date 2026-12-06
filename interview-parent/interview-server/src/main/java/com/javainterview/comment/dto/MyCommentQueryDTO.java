package com.javainterview.comment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 我的评论查询参数。
 */
@Schema(description = "我的评论查询参数")
@Data
public class MyCommentQueryDTO {

    @Schema(description = "页码，从 1 开始", example = "1")
    private Integer pageNo;

    @Schema(description = "每页条数，最大 50", example = "10")
    private Integer pageSize;
}
