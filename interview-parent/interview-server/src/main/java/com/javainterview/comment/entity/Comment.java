package com.javainterview.comment.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 评论与纠错：一级评论 + 一级回复，纠错按类型与状态闭环。
 */
@Data
@TableName("comment")
public class Comment {

    @TableId
    private Long id;

    /**
     * 目标类型：1-题目，2-面经。
     */
    private Integer targetType;

    private Long targetId;

    private Long userId;

    private Long parentId;

    private Long rootId;

    /**
     * 纠错类型：1-答案错误，2-内容过时，3-补充，4-其他；仅题目评论有值。
     */
    private Integer correctionType;

    private String content;

    /**
     * 状态：0-待审，1-发布，2-删除。
     */
    private Integer status;

    /**
     * 纠错状态：0-待处理，1-已修正，2-不采纳。
     */
    private Integer correctionStatus;

    /**
     * 风险提示：0-否，1-是。
     */
    private Integer isRisk;

    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
