package com.javainterview.audit.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 后台操作日志查询参数。
 */
@Schema(description = "后台操作日志查询参数")
@Data
public class AdminAuditLogQueryDTO {

    @Schema(description = "管理员 ID", example = "1")
    private Long adminId;

    @Schema(description = "动作，精确匹配", example = "user.punish")
    private String action;

    @Schema(description = "目标类型：1-题目，2-面经，3-评论，4-用户，5-举报", example = "4")
    private Integer targetType;

    @Schema(description = "目标 ID", example = "2129394915893608450")
    private Long targetId;

    @Schema(description = "页码，从 1 开始", example = "1")
    private Integer pageNo;

    @Schema(description = "每页条数，最大 50", example = "10")
    private Integer pageSize;
}
