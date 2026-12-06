package com.javainterview.audit.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 后台操作日志，审核、下架、处罚等动作留痕。
 */
@Data
@TableName("audit_log")
public class AuditLog {

    @TableId
    private Long id;

    private Long adminId;

    private String action;

    /**
     * 目标类型：0-无，1-题目，2-面经，3-评论，4-用户，5-举报。
     */
    private Integer targetType;

    private Long targetId;

    private String detailJson;

    private String ip;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
