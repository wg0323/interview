package com.javainterview.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 我的评论项，含目标标题与目标是否已删除。
 */
@Schema(description = "我的评论项")
@Data
public class MyCommentItemVO {

    @Schema(description = "评论 ID（字符串形式）", type = "string", example = "2129394915893608450")
    private Long id;

    @Schema(description = "目标类型：1-题目，2-面经", example = "1")
    private Integer targetType;

    @Schema(description = "目标 ID（字符串形式）", type = "string",
            example = "2129394915893608451")
    private Long targetId;

    @Schema(description = "目标标题，已删除时为空", example = "HashMap 的扩容机制")
    private String targetTitle;

    @Schema(description = "目标是否已删除", example = "false")
    private Boolean targetDeleted;

    @Schema(description = "评论内容", example = "这里的扩容阈值写错了")
    private String content;

    @Schema(description = "状态：0-待审，1-发布，2-删除", example = "1")
    private Integer status;

    @Schema(description = "纠错类型：1-答案错误，2-内容过时，3-补充，4-其他；面经评论为空",
            example = "1")
    private Integer correctionType;

    @Schema(description = "纠错状态：0-待处理，1-已修正，2-不采纳", example = "0")
    private Integer correctionStatus;

    @Schema(description = "发布时间", example = "2026-12-06 20:00:00")
    private String createTime;
}
