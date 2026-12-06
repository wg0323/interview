package com.javainterview.content.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 敏感词项。
 */
@Schema(description = "敏感词项")
@Data
public class SensitiveWordItemVO {

    @Schema(description = "敏感词 ID（字符串形式）", type = "string",
            example = "2129394915893608450")
    private Long id;

    @Schema(description = "敏感词", example = "违规词")
    private String word;

    @Schema(description = "状态：0-停用，1-启用", example = "1")
    private Integer status;

    @Schema(description = "创建时间", example = "2026-12-06 20:00:00")
    private String createTime;
}
