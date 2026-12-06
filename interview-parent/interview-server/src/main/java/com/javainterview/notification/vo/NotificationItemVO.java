package com.javainterview.notification.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 站内消息项。
 */
@Schema(description = "站内消息项")
@Data
public class NotificationItemVO {

    @Schema(description = "消息 ID（字符串形式）", type = "string", example = "2129394915893608450")
    private Long id;

    @Schema(description = "类型：1-评论回复，2-面经审核，3-纠错状态，4-举报结果", example = "1")
    private Integer type;

    @Schema(description = "标题", example = "收到新回复")
    private String title;

    @Schema(description = "内容摘要", example = "用户8f3a2c 回复了你的评论：这里写错了")
    private String content;

    @Schema(description = "目标类型：0-无，1-题目，2-面经，3-评论", example = "1")
    private Integer targetType;

    @Schema(description = "目标 ID（字符串形式）", type = "string",
            example = "2129394915893608451")
    private Long targetId;

    @Schema(description = "是否已读", example = "false")
    private Boolean read;

    @Schema(description = "时间", example = "2026-12-06 20:00:00")
    private String createTime;
}
