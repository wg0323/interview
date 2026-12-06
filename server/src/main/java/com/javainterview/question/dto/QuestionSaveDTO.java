package com.javainterview.question.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Data;

/**
 * 后台新增/编辑题目。
 */
@Schema(description = "题目保存参数")
@Data
public class QuestionSaveDTO {

    @Schema(description = "分类 ID", example = "1002")
    @NotNull(message = "分类不能为空")
    private Long categoryId;

    @Schema(description = "题目标题", example = "说说 Java 中 HashMap 的原理？")
    @NotBlank(message = "题目不能为空")
    @Size(max = 255, message = "题目最多 255 个字符")
    private String title;

    @Schema(description = "难度：1-简单，2-中等，3-困难", example = "2")
    @NotNull(message = "难度不能为空")
    @Min(value = 1, message = "难度取值为 1~3")
    @Max(value = 3, message = "难度取值为 1~3")
    private Integer difficulty;

    @Schema(description = "题型：1-基础题，2-场景题，3-排查题", example = "1")
    @NotNull(message = "题型不能为空")
    @Min(value = 1, message = "题型取值为 1~3")
    @Max(value = 3, message = "题型取值为 1~3")
    private Integer type;

    @Schema(description = "标签 ID 列表，1~3 个")
    @NotEmpty(message = "至少选择一个标签")
    @Size(max = 3, message = "标签最多 3 个")
    private List<@NotNull(message = "标签 ID 不能为空") Long> tagIds;

    @Schema(description = "参考答案（Markdown）", example = "### 回答重点\n...")
    @NotBlank(message = "答案不能为空")
    @Size(max = 100000, message = "答案过长")
    private String answerMd;

    @Schema(description = "状态：0-草稿，1-发布，2-下架", example = "1")
    @NotNull(message = "状态不能为空")
    @Min(value = 0, message = "状态取值为 0~2")
    @Max(value = 2, message = "状态取值为 0~2")
    private Integer status;

    @Schema(description = "来源公司，仅后台留存", example = "某互联网公司")
    @Size(max = 64, message = "来源公司最多 64 个字符")
    private String sourceCompany;

    @Schema(description = "来源岗位，仅后台留存", example = "Java 后端")
    @Size(max = 64, message = "来源岗位最多 64 个字符")
    private String sourceRole;

    @Schema(description = "来源年份，仅后台留存", example = "2025")
    @Min(value = 1900, message = "来源年份不合法")
    @Max(value = 2100, message = "来源年份不合法")
    private Integer sourceYear;
}
