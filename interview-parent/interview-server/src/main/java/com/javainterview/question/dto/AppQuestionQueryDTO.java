package com.javainterview.question.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * C 端题库查询参数。
 */
@Schema(description = "C 端题库查询参数")
@Data
public class AppQuestionQueryDTO {

    @Schema(description = "页码，从 1 开始", example = "1")
    private Integer pageNo;

    @Schema(description = "每页条数，1~50", example = "10")
    private Integer pageSize;

    @Schema(description = "分类 ID", example = "1002")
    private Long categoryId;

    @Schema(description = "标签 ID", example = "2129394943441797123")
    private Long tagId;

    @Schema(description = "难度：1-简单，2-中等，3-困难", example = "2")
    private Integer difficulty;

    @Schema(description = "题型：1-基础题，2-场景题，3-排查题", example = "1")
    private Integer type;

    @Schema(description = "排序：default-默认，latest-最新更新", example = "default")
    private String sort;
}
