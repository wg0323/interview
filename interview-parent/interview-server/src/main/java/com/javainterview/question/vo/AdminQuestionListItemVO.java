package com.javainterview.question.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 后台题目列表项。
 */
@Schema(description = "后台题目列表项")
@Data
public class AdminQuestionListItemVO {

    @Schema(description = "题目 ID（字符串形式，防 JS 精度丢失）", type = "string", example = "2129394915893608450")
    private Long id;

    @Schema(description = "题目标题", example = "说说 Java 中 HashMap 的原理？")
    private String title;

    @Schema(description = "分类 ID（字符串形式）", type = "string", example = "1002")
    private Long categoryId;

    @Schema(description = "分类名称", example = "集合")
    private String categoryName;

    @Schema(description = "难度：1-简单，2-中等，3-困难", example = "2")
    private Integer difficulty;

    @Schema(description = "题型：1-基础题，2-场景题，3-排查题", example = "1")
    private Integer type;

    @Schema(description = "状态：0-草稿，1-发布，2-下架", example = "1")
    private Integer status;

    @Schema(description = "答案来源：0-原文，1-改写，2-AI 补写", example = "2")
    private Integer answerSourceType;

    @Schema(description = "校对状态：0-未校对，1-通过，2-存疑", example = "0")
    private Integer reviewStatus;

    @Schema(description = "更新时间", example = "2026-12-06 10:00:00")
    private LocalDateTime updateTime;
}
