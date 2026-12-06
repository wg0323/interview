package com.javainterview.comment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 纠错标记参数。
 */
@Schema(description = "纠错标记参数")
@Data
public class CorrectionMarkDTO {

    @Schema(description = "纠错状态：1-已修正，2-不采纳", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "1")
    @NotNull(message = "纠错状态不能为空")
    @Min(value = 1, message = "纠错状态取值 1、2")
    @Max(value = 2, message = "纠错状态取值 1、2")
    private Integer correctionStatus;
}
