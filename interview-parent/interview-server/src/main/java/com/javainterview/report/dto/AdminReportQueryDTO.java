package com.javainterview.report.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 后台举报查询参数。
 */
@Schema(description = "后台举报查询参数")
@Data
public class AdminReportQueryDTO {

    @Schema(description = "状态筛选：0-待处理，1-已处置，2-驳回；不传为全部", example = "0")
    private Integer status;

    @Schema(description = "页码，从 1 开始", example = "1")
    private Integer pageNo;

    @Schema(description = "每页条数，最大 50", example = "10")
    private Integer pageSize;
}
