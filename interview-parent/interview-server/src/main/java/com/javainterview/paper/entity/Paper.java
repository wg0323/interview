package com.javainterview.paper.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 题单：一次生成的题目集合，分类与数量为生成时的选择。
 */
@Data
@TableName("paper")
public class Paper {

    @TableId
    private Long id;

    /**
     * 所选分类 ID，逗号分隔。
     */
    private String categoryIds;

    private Integer itemCount;

    private Long creatorUserId;

    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
