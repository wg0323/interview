package com.javainterview.question.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 题目内容校对标注参数。
 */
@Schema(description = "题目内容校对标注参数")
@Data
public class QuestionReviewDTO {

    @Schema(description = "校对结果：1-通过，2-存疑", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "1")
    @NotNull(message = "校对结果不能为空")
    @Min(value = 1, message = "校对结果取值为 1、2")
    @Max(value = 2, message = "校对结果取值为 1、2")
    private Integer status;

    @Schema(description = "备注，最多 255 字", example = "答案与官方文档一致")
    @Size(max = 255, message = "备注最多 255 个字符")
    private String note;
}
