package com.javainterview.experience.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 面经列表项，字段与小程序 ExperienceCard 对齐。
 */
@Schema(description = "面经列表项")
@Data
public class ExperienceListItemVO {

    @Schema(description = "面经 ID（字符串形式，防 JS 精度丢失）", type = "string",
            example = "2129394915893608450")
    private Long id;

    @Schema(description = "作者昵称，已注销账号展示为「已注销用户」", example = "用户8f3a2c")
    private String authorName;

    @Schema(description = "作者头像地址，空串使用默认头像", example = "")
    private String avatarUrl;

    @Schema(description = "公司，匿名时展示为「匿名」，未填写展示为「未填写公司」", example = "匿名")
    private String company;

    @Schema(description = "岗位", example = "Java 后端开发")
    private String role;

    @Schema(description = "面试日期 yyyy-MM-dd", example = "2026-11-20")
    private String interviewDate;

    @Schema(description = "面试轮次", example = "二面")
    private String round;

    @Schema(description = "结果：待定 / 通过 / 未通过", example = "通过")
    private String result;

    @Schema(description = "正文摘要", example = "一面问了 HashMap 扩容和线程池参数……")
    private String excerpt;

    @Schema(description = "引用题目数", example = "3")
    private Integer questionCount;

    @Schema(description = "点赞数", example = "12")
    private Integer likeCount;

    @Schema(description = "评论数", example = "4")
    private Integer commentCount;

    @Schema(description = "发布时间", example = "2026-11-21 10:00:00")
    private String createTime;
}
