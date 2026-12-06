package com.javainterview.experience.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 后台查看的补充题目，含审核状态与可选答案。
 */
@Schema(description = "后台补充题目")
@Data
public class AdminSupplementVO {

    @Schema(description = "补充题目 ID（字符串形式）", type = "string",
            example = "2129394915893608451")
    private Long id;

    @Schema(description = "题目文本", example = "如何排查 Full GC 频繁？")
    private String title;

    @Schema(description = "可选答案", example = "先看 GC 日志，再看堆占用……")
    private String answerMd;

    @Schema(description = "状态：0-待审，1-入库，2-未通过", example = "0")
    private Integer status;
}
