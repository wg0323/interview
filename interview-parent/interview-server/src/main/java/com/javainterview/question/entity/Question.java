package com.javainterview.question.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 题目元数据，答案在 question_answer。
 */
@Data
@TableName("question")
public class Question {

    @TableId
    private Long id;

    private Long categoryId;

    private String title;

    private Integer difficulty;

    private Integer type;

    private String sourceCompany;

    private String sourceRole;

    private Integer sourceYear;

    private Integer status;

    private Integer answerSourceType;

    private Integer reviewStatus;

    private String reviewNote;

    private Long reviewBy;

    private LocalDateTime reviewTime;

    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
