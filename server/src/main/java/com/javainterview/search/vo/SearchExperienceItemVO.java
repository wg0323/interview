package com.javainterview.search.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 面经搜索结果。
 */
@Schema(description = "面经搜索结果")
@Data
public class SearchExperienceItemVO {

    @Schema(description = "面经 ID（字符串形式）", type = "string")
    private Long id;

    @Schema(description = "面经标题")
    private String title;

    @Schema(description = "带 <mark> 高亮的标题")
    private String highlightTitle;

    @Schema(description = "带 <mark> 高亮的正文摘要")
    private String snippet;

    @Schema(description = "公司，匿名时为空")
    private String company;

    @Schema(description = "岗位")
    private String role;

    @Schema(description = "面试时间")
    private String interviewDate;

    @Schema(description = "轮次")
    private String round;

    @Schema(description = "结果")
    private String result;

    @Schema(description = "点赞数")
    private Integer likeCount;

    @Schema(description = "评论数")
    private Integer commentCount;
}
