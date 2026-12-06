package com.javainterview.experience.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 面经点赞，用户与面经联合唯一。
 */
@Data
@TableName("experience_like")
public class ExperienceLike {

    @TableId
    private Long id;

    private Long userId;

    private Long experienceId;

    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
