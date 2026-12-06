package com.javainterview.search.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * ES 同步 Outbox，worker 按状态与下次重试时间轮询。
 */
@Data
@TableName("search_outbox")
public class SearchOutbox {

    @TableId
    private Long id;

    private Integer aggregateType;

    private Long aggregateId;

    private Integer operation;

    private String payloadJson;

    private Integer status;

    private Integer retryCount;

    private LocalDateTime nextRetryTime;

    private String errorMessage;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
