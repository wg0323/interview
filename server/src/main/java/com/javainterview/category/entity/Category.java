package com.javainterview.category.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 题库分类。
 */
@Data
@TableName("category")
public class Category {

    @TableId
    private Long id;

    private String name;

    private String description;

    private String imageUrl;

    private Integer sort;

    private Integer status;

    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
