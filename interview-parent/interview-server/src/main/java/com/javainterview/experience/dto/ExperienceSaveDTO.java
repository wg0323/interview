package com.javainterview.experience.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;

/**
 * 发布或编辑面经参数。
 */
@Schema(description = "发布或编辑面经参数")
@Data
public class ExperienceSaveDTO {

    @Schema(description = "公司名称，可为空；匿名时 C 端展示为匿名", example = "某互联网公司")
    @Size(max = 64, message = "公司名称最多 64 个字符")
    private String company;

    @Schema(description = "公司是否匿名", example = "true")
    private Boolean companyAnonymous;

    @Schema(description = "岗位", example = "Java 后端开发")
    @NotBlank(message = "岗位不能为空")
    @Size(max = 32, message = "岗位最多 32 个字符")
    private String role;

    @Schema(description = "面试日期，格式 yyyy-MM-dd", example = "2026-11-20")
    private LocalDate interviewDate;

    @Schema(description = "面试轮次", example = "二面")
    @NotBlank(message = "轮次不能为空")
    @Size(max = 32, message = "轮次最多 32 个字符")
    private String round;

    @Schema(description = "结果：0-待定，1-通过，2-未通过", example = "0")
    @Min(value = 0, message = "结果取值 0、1、2")
    @Max(value = 2, message = "结果取值 0、1、2")
    private Integer result;

    @Schema(description = "面经正文，纯文本", example = "一面问了 HashMap 扩容和线程池参数……")
    @NotBlank(message = "面经正文不能为空")
    @Size(max = 2000, message = "正文最多 2000 个字符")
    private String content;

    @Schema(description = "标签 ID，最多 5 个", example = "[\"3\", \"5\"]")
    @Size(max = 5, message = "标签最多选择 5 个")
    private List<Long> tagIds;

    @Schema(description = "引用题目 ID，最多 20 个", example = "[\"2129394915893608450\"]")
    @Size(max = 20, message = "引用题目最多 20 个")
    private List<Long> questionIds;

    @Schema(description = "补充题目，最多 5 个")
    @Size(max = 5, message = "补充题目最多 5 个")
    @Valid
    private List<SupplementDTO> supplements;

    @Schema(description = "补充题目")
    @Data
    public static class SupplementDTO {

        @Schema(description = "题目文本", example = "如何排查 Full GC 频繁？")
        @NotBlank(message = "补充题目不能为空")
        @Size(max = 255, message = "补充题目最多 255 个字符")
        private String title;

        @Schema(description = "可选答案", example = "先看 GC 日志，再看堆占用……")
        @Size(max = 5000, message = "补充答案最多 5000 个字符")
        private String answerMd;
    }
}
