package com.javainterview.experience.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 面经引用的题目或补充题目。
 */
@Schema(description = "面经引用题目")
@Data
public class ExperienceQuestionVO {

    @Schema(description = "正式题目 ID，补充题未入库时为空", type = "string",
            example = "2129394915893608450")
    private Long questionId;

    @Schema(description = "补充题目 ID，正式题为空", type = "string",
            example = "2129394915893608451")
    private Long supplementId;

    @Schema(description = "引用时标题快照", example = "HashMap 的扩容机制")
    private String title;

    @Schema(description = "补充题是否仍未入库", example = "true")
    private Boolean pending;
}
