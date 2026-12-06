package com.javainterview.question.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 标签展示。
 */
@Schema(description = "标签")
@Data
public class TagVO {

    @Schema(description = "标签 ID（字符串形式，防 JS 精度丢失）", type = "string", example = "2129394934155608066")
    private Long id;

    @Schema(description = "标签名称", example = "Java基础")
    private String name;
}
