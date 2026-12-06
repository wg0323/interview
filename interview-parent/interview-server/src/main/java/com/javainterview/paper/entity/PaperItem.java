package com.javainterview.paper.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 题单条目：生成时固化题目快照，题目后续下架不影响本单内容。
 */
@Data
@TableName("paper_item")
public class PaperItem {

    @TableId
    private Long id;

    private Long paperId;

    private Long questionId;

    private String titleSnapshot;

    private String categoryNameSnapshot;

    private Integer difficultySnapshot;

    private Integer sort;

    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
