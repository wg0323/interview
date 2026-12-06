package com.javainterview.report.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 提交举报参数。
 */
@Schema(description = "提交举报参数")
@Data
public class ReportCreateDTO {

    @Schema(description = "目标类型：1-面经，2-评论，3-纠错评论",
            requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "目标类型不能为空")
    @Min(value = 1, message = "目标类型取值 1~3")
    @Max(value = 3, message = "目标类型取值 1~3")
    private Integer targetType;

    @Schema(description = "目标 ID", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "2129394915893608450")
    @NotNull(message = "目标 ID 不能为空")
    private Long targetId;

    @Schema(description = "举报类型：1-广告引流，2-辱骂攻击，3-侵犯隐私，4-内容不实，5-其他，6-违法违规",
            requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "举报类型不能为空")
    @Min(value = 1, message = "举报类型取值 1~6")
    @Max(value = 6, message = "举报类型取值 1~6")
    private Integer reasonType;

    @Schema(description = "举报说明，最多 500 字", example = "评论中包含人身攻击")
    @Size(max = 500, message = "举报说明最多 500 个字符")
    private String reasonText;
}
