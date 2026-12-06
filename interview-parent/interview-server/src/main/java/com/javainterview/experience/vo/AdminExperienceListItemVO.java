package com.javainterview.experience.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 后台面经列表项，含真实公司与作者。
 */
@Schema(description = "后台面经列表项")
@Data
public class AdminExperienceListItemVO {

    @Schema(description = "面经 ID（字符串形式）", type = "string", example = "2129394915893608450")
    private Long id;

    @Schema(description = "作者用户 ID（字符串形式）", type = "string",
            example = "2129394915893608451")
    private Long userId;

    @Schema(description = "作者昵称", example = "用户8f3a2c")
    private String authorName;

    @Schema(description = "真实公司名称", example = "某互联网公司")
    private String company;

    @Schema(description = "公司是否匿名", example = "true")
    private Boolean companyAnonymous;

    @Schema(description = "岗位", example = "Java 后端开发")
    private String role;

    @Schema(description = "面试日期 yyyy-MM-dd", example = "2026-11-20")
    private String interviewDate;

    @Schema(description = "面试轮次", example = "二面")
    private String round;

    @Schema(description = "结果：待定 / 通过 / 未通过", example = "待定")
    private String result;

    @Schema(description = "状态：0-待审，1-发布，2-驳回，3-下架", example = "0")
    private Integer status;

    @Schema(description = "点赞数", example = "0")
    private Integer likeCount;

    @Schema(description = "评论数", example = "0")
    private Integer commentCount;

    @Schema(description = "提交时间", example = "2026-11-21 10:00:00")
    private String createTime;
}
