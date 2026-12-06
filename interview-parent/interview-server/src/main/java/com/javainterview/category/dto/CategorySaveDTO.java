package com.javainterview.category.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 后台新增/编辑分类。
 */
@Schema(description = "分类保存参数")
@Data
public class CategorySaveDTO {

    @Schema(description = "分类名称", example = "Java 基础")
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 32, message = "分类名称最多 32 个字符")
    private String name;

    @Schema(description = "一句话说明", example = "语法、面向对象与版本新特性")
    @Size(max = 128, message = "分类说明最多 128 个字符")
    private String description;

    @Schema(description = "1:1 分类图地址", example = "http://127.0.0.1:9000/interview/category/java.jpg")
    @Size(max = 512, message = "分类图地址最多 512 个字符")
    private String imageUrl;

    @Schema(description = "排序值，越小越靠前", example = "10")
    @NotNull(message = "排序值不能为空")
    @Min(value = 0, message = "排序值不能为负")
    private Integer sort;

    @Schema(description = "状态：0-停用，1-上线，2-即将上线", example = "1")
    @NotNull(message = "状态不能为空")
    @Min(value = 0, message = "状态取值为 0~2")
    @Max(value = 2, message = "状态取值为 0~2")
    private Integer status;
}
