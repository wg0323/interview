package com.javainterview.experience.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 面经中题库没有的补充题目，M3 只记录并展示「待入库」。
 */
@Data
@TableName("supplement_question")
public class SupplementQuestion {

    @TableId
    private Long id;

    private Long experienceId;

    private Long userId;

    private String title;

    private String answerMd;

    /**
     * 状态：0-待审，1-入库，2-未通过。
     */
    private Integer status;

    private Long convertedQuestionId;

    private String rejectReason;

    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
