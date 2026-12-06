package com.javainterview.question.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 题目答案，与题目 1:1。
 */
@Data
@TableName("question_answer")
public class QuestionAnswer {

    @TableId
    private Long id;

    private Long questionId;

    private String answerMd;

    private String answerText;

    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
