package com.javainterview.experience.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 面经正文（1:1），search_text 供 ES 索引。
 */
@Data
@TableName("experience_content")
public class ExperienceContent {

    @TableId
    private Long id;

    private Long experienceId;

    private String content;

    private String searchText;

    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
