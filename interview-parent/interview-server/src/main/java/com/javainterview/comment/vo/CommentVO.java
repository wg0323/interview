package com.javainterview.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * 评论项：一级评论包含其一级回复。
 */
@Schema(description = "评论项")
@Data
public class CommentVO {

    @Schema(description = "评论 ID（字符串形式）", type = "string", example = "2129394915893608450")
    private Long id;

    @Schema(description = "目标类型：1-题目，2-面经", example = "1")
    private Integer targetType;

    @Schema(description = "目标 ID（字符串形式）", type = "string",
            example = "2129394915893608451")
    private Long targetId;

    @Schema(description = "评论用户 ID（字符串形式）", type = "string",
            example = "2129394915893608452")
    private Long userId;

    @Schema(description = "评论人昵称", example = "用户8f3a2c")
    private String authorName;

    @Schema(description = "评论人头像，空串使用默认头像", example = "")
    private String avatarUrl;

    @Schema(description = "评论内容", example = "这里的扩容阈值写错了")
    private String content;

    @Schema(description = "父评论 ID，一级评论为 0", type = "string",
            example = "2129394915893608450")
    private Long parentId;

    @Schema(description = "根评论 ID，一级评论为 0", type = "string",
            example = "2129394915893608450")
    private Long rootId;

    @Schema(description = "纠错类型：1-答案错误，2-内容过时，3-补充，4-其他", example = "1")
    private Integer correctionType;

    @Schema(description = "纠错状态：0-待处理，1-已修正，2-不采纳", example = "0")
    private Integer correctionStatus;

    @Schema(description = "状态：0-待审，1-发布，2-删除", example = "1")
    private Integer status;

    @Schema(description = "是否标记风险提示", example = "false")
    private Boolean risk;

    @Schema(description = "发布时间", example = "2026-12-06 20:00:00")
    private String createTime;

    @Schema(description = "一级回复")
    private List<CommentVO> replies;
}
