package com.javainterview.report.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 举报：内容快照在提交时固化，处置结果通知举报人。
 */
@Data
@TableName("report")
public class Report {

    @TableId
    private Long id;

    private Long reporterId;

    /**
     * 目标类型：1-面经，2-评论，3-纠错评论。
     */
    private Integer targetType;

    private Long targetId;

    /**
     * 举报类型：1-广告引流，2-辱骂攻击，3-侵犯隐私，4-内容不实，5-其他，6-违法违规。
     */
    private Integer reasonType;

    private String reasonText;

    private String snapshotJson;

    /**
     * 状态：0-待处理，1-已处置，2-驳回。
     */
    private Integer status;

    private Long handledBy;

    private LocalDateTime handledTime;

    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
