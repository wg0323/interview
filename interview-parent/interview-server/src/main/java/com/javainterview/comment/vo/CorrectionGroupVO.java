package com.javainterview.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 按题目聚合的待处理纠错。
 */
@Schema(description = "待处理纠错聚合")
@Data
public class CorrectionGroupVO {

    @Schema(description = "题目 ID（字符串形式）", type = "string",
            example = "2129394915893608450")
    private Long questionId;

    @Schema(description = "题目标题", example = "HashMap 的扩容机制")
    private String questionTitle;

    @Schema(description = "待处理纠错数", example = "3")
    private Integer pendingCount;

    @Schema(description = "最近一条纠错时间", example = "2026-12-06 20:00:00")
    private String latestTime;
}
