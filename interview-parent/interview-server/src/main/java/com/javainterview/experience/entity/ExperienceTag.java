package com.javainterview.experience.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 面经标签关联，复用题库标签。
 */
@Data
@TableName("experience_tag")
public class ExperienceTag {

    @TableId
    private Long id;

    private Long experienceId;

    private Long tagId;

    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
