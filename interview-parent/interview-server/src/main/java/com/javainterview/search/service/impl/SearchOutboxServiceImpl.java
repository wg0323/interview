package com.javainterview.search.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.javainterview.search.constant.SearchOutboxConstant;
import com.javainterview.search.converter.ExperienceDocumentConverter;
import com.javainterview.search.converter.QuestionDocumentConverter;
import com.javainterview.search.dto.ExperienceDocumentDTO;
import com.javainterview.search.dto.QuestionDocumentDTO;
import com.javainterview.search.entity.OutboxEvent;
import com.javainterview.search.mapper.OutboxEventMapper;
import com.javainterview.search.service.SearchOutboxService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 搜索 Outbox 实现：向 outbox_event 纯追加写入，由 Debezium CDC 投递到 Kafka。
 */
@Service
@RequiredArgsConstructor
public class SearchOutboxServiceImpl implements SearchOutboxService {

    private final OutboxEventMapper outboxEventMapper;
    private final ObjectMapper objectMapper;

    @Override
    public void upsertQuestion(QuestionDocumentDTO document) {
        append(SearchOutboxConstant.AGGREGATE_QUESTION, document.getId(),
                SearchOutboxConstant.OPERATION_UPSERT,
                QuestionDocumentConverter.toPayload(document), "搜索文档序列化失败");
    }

    @Override
    public void upsertExperience(ExperienceDocumentDTO document) {
        append(SearchOutboxConstant.AGGREGATE_EXPERIENCE, document.getId(),
                SearchOutboxConstant.OPERATION_UPSERT,
                ExperienceDocumentConverter.toPayload(document), "面经搜索文档序列化失败");
    }

    @Override
    public void deleteByAggregate(int aggregateType, Long aggregateId) {
        append(aggregateType, aggregateId, SearchOutboxConstant.OPERATION_DELETE, null, null);
    }

    private void append(int aggregateType, Long aggregateId, int operation,
                        Map<String, Object> payload, String errorMessage) {
        OutboxEvent event = new OutboxEvent();
        event.setAggregateType(String.valueOf(aggregateType));
        event.setAggregateId(aggregateId);
        event.setOperation(operation);
        if (payload != null) {
            try {
                event.setPayloadJson(objectMapper.writeValueAsString(payload));
            } catch (JsonProcessingException exception) {
                throw new IllegalStateException(errorMessage, exception);
            }
        }
        outboxEventMapper.insert(event);
    }
}
