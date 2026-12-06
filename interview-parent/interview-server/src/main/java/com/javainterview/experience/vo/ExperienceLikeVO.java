package com.javainterview.experience.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 点赞结果。
 */
@Schema(description = "点赞结果")
@Data
public class ExperienceLikeVO {

    @Schema(description = "当前用户是否已点赞", example = "true")
    private Boolean liked;

    @Schema(description = "最新点赞数", example = "13")
    private Integer likeCount;
}
