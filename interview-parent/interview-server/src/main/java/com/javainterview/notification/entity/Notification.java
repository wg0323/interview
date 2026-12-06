package com.javainterview.notification.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 站内消息：评论回复、面经审核、纠错状态与举报结果。
 */
@Data
@TableName("notification")
public class Notification {

    @TableId
    private Long id;

    private Long userId;

    /**
     * 类型：1-评论回复，2-面经审核，3-纠错状态，4-举报结果。
     */
    private Integer type;

    private String title;

    private String content;

    /**
     * 目标类型：0-无，1-题目，2-面经，3-评论。
     */
    private Integer targetType;

    private Long targetId;

    private Integer isRead;

    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
