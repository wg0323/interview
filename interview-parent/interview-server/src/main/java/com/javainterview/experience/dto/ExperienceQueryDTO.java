package com.javainterview.experience.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * C 端面经列表查询参数。
 */
@Schema(description = "面经列表查询参数")
@Data
public class ExperienceQueryDTO {

    @Schema(description = "排序：latest-最新，hot-热门（赞 + 评论）", example = "latest")
    private String sort;

    @Schema(description = "标签 ID 筛选", example = "3")
    private Long tagId;

    @Schema(description = "页码，从 1 开始", example = "1")
    private Integer pageNo;

    @Schema(description = "每页条数，最大 50", example = "10")
    private Integer pageSize;
}
