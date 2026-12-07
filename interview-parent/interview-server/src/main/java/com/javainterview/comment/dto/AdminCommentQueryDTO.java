package com.javainterview.comment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 后台评论查询参数。
 */
@Schema(description = "后台评论查询参数")
@Data
public class AdminCommentQueryDTO {

    @Schema(description = "状态筛选：0-待审，1-发布，2-删除；不传为全部", example = "0")
    private Integer status;

    @Schema(description = "目标类型：1-题目，2-面经；不传为全部", example = "2")
    private Integer targetType;

    @Schema(description = "目标 ID，用于按题目/面经筛选", example = "2129394915893608450")
    private Long targetId;

    @Schema(description = "纠错状态：0-待处理，1-已修正，2-不采纳；不传为全部", example = "0")
    private Integer correctionStatus;

    @Schema(description = "页码，从 1 开始", example = "1")
    private Integer pageNo;

    @Schema(description = "每页条数，最大 50", example = "10")
    private Integer pageSize;
}
