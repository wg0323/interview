package com.javainterview.experience.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 我的面经列表项，含审核状态与驳回原因。
 */
@Schema(description = "我的面经列表项")
@Data
public class MyExperienceItemVO {

    @Schema(description = "面经 ID（字符串形式）", type = "string", example = "2129394915893608450")
    private Long id;

    @Schema(description = "公司，匿名时展示为「匿名」", example = "匿名")
    private String company;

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

    @Schema(description = "驳回原因，仅驳回时非空", example = "正文包含公司机密信息")
    private String rejectReason;

    @Schema(description = "点赞数", example = "0")
    private Integer likeCount;

    @Schema(description = "评论数", example = "0")
    private Integer commentCount;

    @Schema(description = "提交时间", example = "2026-11-21 10:00:00")
    private String createTime;
}
