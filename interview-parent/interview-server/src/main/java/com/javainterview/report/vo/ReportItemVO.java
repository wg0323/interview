package com.javainterview.report.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 后台举报项，含被举报内容快照。
 */
@Schema(description = "后台举报项")
@Data
public class ReportItemVO {

    @Schema(description = "举报 ID（字符串形式）", type = "string", example = "2129394915893608450")
    private Long id;

    @Schema(description = "举报人 ID（字符串形式）", type = "string",
            example = "2129394915893608451")
    private Long reporterId;

    @Schema(description = "举报人昵称", example = "用户8f3a2c")
    private String reporterName;

    @Schema(description = "目标类型：1-面经，2-评论，3-纠错评论", example = "2")
    private Integer targetType;

    @Schema(description = "目标 ID（字符串形式）", type = "string",
            example = "2129394915893608452")
    private Long targetId;

    @Schema(description = "举报类型：1-广告引流，2-辱骂攻击，3-侵犯隐私，4-内容不实，5-其他，6-违法违规",
            example = "2")
    private Integer reasonType;

    @Schema(description = "举报说明", example = "评论中包含人身攻击")
    private String reasonText;

    @Schema(description = "被举报内容快照", example = "{\"content\":\"...\"}")
    private String snapshot;

    @Schema(description = "状态：0-待处理，1-已处置，2-驳回", example = "0")
    private Integer status;

    @Schema(description = "处置管理员 ID", type = "string", example = "1")
    private Long handledBy;

    @Schema(description = "处置时间", example = "2026-12-06 20:00:00")
    private String handledTime;

    @Schema(description = "举报时间", example = "2026-12-06 19:00:00")
    private String createTime;
}
