package com.javainterview.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 后台用户查询参数。
 */
@Schema(description = "后台用户查询参数")
@Data
public class AdminUserQueryDTO {

    @Schema(description = "关键词：昵称模糊或手机号后四位精确", example = "8000")
    private String keyword;

    @Schema(description = "状态筛选：0-正常，1-禁言，2-封禁；不传为全部", example = "0")
    private Integer status;

    @Schema(description = "页码，从 1 开始", example = "1")
    private Integer pageNo;

    @Schema(description = "每页条数，最大 50", example = "10")
    private Integer pageSize;
}
