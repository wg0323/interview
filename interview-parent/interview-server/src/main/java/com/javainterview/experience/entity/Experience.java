package com.javainterview.experience.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 面经元数据，正文在 experience_content。
 */
@Data
@TableName("experience")
public class Experience {

    @TableId
    private Long id;

    private Long userId;

    private String company;

    /**
     * 公司是否匿名：0-否，1-是。
     */
    private Integer isCompanyAnonymous;

    private String role;

    private LocalDate interviewDate;

    private String round;

    /**
     * 结果：0-待定，1-通过，2-未通过。
     */
    private Integer result;

    /**
     * 状态：0-待审，1-发布，2-驳回，3-下架。
     */
    private Integer status;

    private String rejectReason;

    private Integer likeCount;

    private Integer commentCount;

    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
