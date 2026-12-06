package com.javainterview.category.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * C 端分类卡片，不返回题量。
 */
@Schema(description = "分类卡片")
@Data
public class AppCategoryVO {

    @Schema(description = "分类 ID（字符串形式，防 JS 精度丢失）", type = "string", example = "1001")
    private Long id;

    @Schema(description = "分类名称", example = "Java 基础")
    private String name;

    @Schema(description = "分类说明，仅分类详情页展示", example = "语法、面向对象与版本新特性")
    private String description;

    @Schema(description = "1:1 分类图地址", example = "http://127.0.0.1:9000/interview/category/java.jpg")
    private String imageUrl;

    @Schema(description = "排序值，越小越靠前", example = "10")
    private Integer sort;

    @Schema(description = "状态：1-上线，2-即将上线", example = "1")
    private Integer status;
}
