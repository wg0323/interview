package com.javainterview.content.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 敏感词兜底词库，与微信机审共同决定内容是否直接发布。
 */
@Data
@TableName("sensitive_word")
public class SensitiveWord {

    @TableId
    private Long id;

    private String word;

    private Integer status;

    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
