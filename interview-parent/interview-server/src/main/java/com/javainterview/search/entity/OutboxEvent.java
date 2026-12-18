package com.javainterview.search.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * ES 同步事件（outbox_event），只允许追加写入，由 Debezium CDC 投递到 Kafka。
 */
@Data
@TableName("outbox_event")
public class OutboxEvent {

    @TableId
    private Long id;

    private String aggregateType;

    private Long aggregateId;

    private Integer operation;

    private String payloadJson;

    private LocalDateTime createTime;
}
