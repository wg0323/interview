package com.javainterview.question.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 题目标签关联。
 */
@Data
@TableName("question_tag")
public class QuestionTag {

    @TableId
    private Long id;

    private Long questionId;

    private Long tagId;

    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
