package com.javainterview.question.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 后台题库查询参数。
 */
@Schema(description = "后台题库查询参数")
@Data
public class AdminQuestionQueryDTO {

    @Schema(description = "页码，从 1 开始", example = "1")
    private Integer pageNo;

    @Schema(description = "每页条数，1~50", example = "10")
    private Integer pageSize;

    @Schema(description = "分类 ID", example = "1002")
    private Long categoryId;

    @Schema(description = "状态：0-草稿，1-发布，2-下架", example = "1")
    private Integer status;

    @Schema(description = "难度：1-简单，2-中等，3-困难", example = "2")
    private Integer difficulty;

    @Schema(description = "题型：1-基础题，2-场景题，3-排查题", example = "1")
    private Integer type;

    @Schema(description = "答案来源：0-原文，1-改写，2-AI 补写；不传为全部", example = "2")
    private Integer answerSourceType;

    @Schema(description = "校对状态：0-未校对，1-通过，2-存疑；不传为全部", example = "0")
    private Integer reviewStatus;

    @Schema(description = "标题前缀关键字，仅后台使用", example = "HashMap")
    private String keyword;
}
