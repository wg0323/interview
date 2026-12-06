package com.javainterview.audit.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 后台操作日志项。
 */
@Schema(description = "后台操作日志项")
@Data
public class AuditLogItemVO {

    @Schema(description = "日志 ID（字符串形式）", type = "string", example = "2129394915893608450")
    private Long id;

    @Schema(description = "管理员 ID（字符串形式）", type = "string", example = "1")
    private Long adminId;

    @Schema(description = "管理员用户名", example = "admin")
    private String adminName;

    @Schema(description = "动作", example = "user.punish")
    private String action;

    @Schema(description = "目标类型：1-题目，2-面经，3-评论，4-用户，5-举报", example = "4")
    private Integer targetType;

    @Schema(description = "目标 ID（字符串形式）", type = "string",
            example = "2129394915893608451")
    private Long targetId;

    @Schema(description = "详情 JSON", example = "{\"type\":\"mute7\"}")
    private String detail;

    @Schema(description = "操作 IP", example = "127.0.0.1")
    private String ip;

    @Schema(description = "操作时间", example = "2026-12-06 20:00:00")
    private String createTime;
}
