package com.javainterview.paper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 题单条目，字段均为生成时的快照。
 */
@Schema(description = "题单条目")
@Data
public class PaperItemVO {

    @Schema(description = "题目 ID（字符串形式，防 JS 精度丢失）", type = "string",
            example = "2129394915893608450")
    private Long questionId;

    @Schema(description = "题目标题快照", example = "HashMap 的扩容机制")
    private String title;

    @Schema(description = "分类名称快照", example = "集合")
    private String categoryName;

    @Schema(description = "难度快照：1-简单，2-中等，3-困难", example = "2")
    private Integer difficulty;

    @Schema(description = "题单内顺序，从 1 开始", example = "1")
    private Integer sort;

    @Schema(description = "题目是否已下架，下架后不可查看详情", example = "false")
    private Boolean offline;
}
