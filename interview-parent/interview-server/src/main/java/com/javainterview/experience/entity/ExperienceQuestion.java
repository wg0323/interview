package com.javainterview.experience.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 面经引用的题目或补充题目，title_snapshot 为引用时标题。
 */
@Data
@TableName("experience_question")
public class ExperienceQuestion {

    @TableId
    private Long id;

    private Long experienceId;

    private Long questionId;

    private Long supplementId;

    private String titleSnapshot;

    private Integer sort;

    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
