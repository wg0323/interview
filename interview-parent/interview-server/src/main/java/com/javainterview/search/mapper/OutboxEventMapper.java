package com.javainterview.search.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.javainterview.search.entity.OutboxEvent;

/**
 * ES 同步事件（outbox_event）数据访问。
 */
public interface OutboxEventMapper extends BaseMapper<OutboxEvent> {
}
