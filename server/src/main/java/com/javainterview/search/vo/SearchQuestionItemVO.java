package com.javainterview.search.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * 题目搜索结果，摘要只返回高亮片段。
 */
@Schema(description = "题目搜索结果")
@Data
public class SearchQuestionItemVO {

    @Schema(description = "题目 ID（字符串形式）", type = "string")
    private Long id;

    @Schema(description = "题目标题")
    private String title;

    @Schema(description = "带 <mark> 高亮的标题")
    private String highlightTitle;

    @Schema(description = "带 <mark> 高亮的答案摘要")
    private String snippet;

    @Schema(description = "分类 ID（字符串形式）", type = "string")
    private Long categoryId;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "标签名称列表")
    private List<String> tags;

    @Schema(description = "难度：1-简单，2-中等，3-困难")
    private Integer difficulty;

    @Schema(description = "题型：1-基础题，2-场景题，3-排查题")
    private Integer type;
}
