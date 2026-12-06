package com.javainterview.search.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.javainterview.search.constant.SearchOutboxConstant;
import com.javainterview.search.converter.ExperienceDocumentConverter;
import com.javainterview.search.converter.QuestionDocumentConverter;
import com.javainterview.search.dto.ExperienceDocumentDTO;
import com.javainterview.search.dto.QuestionDocumentDTO;
import com.javainterview.search.entity.SearchOutbox;
import com.javainterview.search.mapper.SearchOutboxMapper;
import com.javainterview.search.service.SearchOutboxService;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 搜索 Outbox 实现：同一聚合只保留一条待同步记录。
 */
@Service
@RequiredArgsConstructor
public class SearchOutboxServiceImpl extends ServiceImpl<SearchOutboxMapper, SearchOutbox>
        implements SearchOutboxService {

    private final ObjectMapper objectMapper;

    @Override
    public void upsertQuestion(QuestionDocumentDTO document) {
        removeByAggregate(SearchOutboxConstant.AGGREGATE_QUESTION, document.getId());
        SearchOutbox outbox = newOutbox(SearchOutboxConstant.AGGREGATE_QUESTION,
                document.getId(), SearchOutboxConstant.OPERATION_UPSERT);
        try {
            outbox.setPayloadJson(objectMapper.writeValueAsString(
                    QuestionDocumentConverter.toPayload(document)));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("搜索文档序列化失败", exception);
        }
        save(outbox);
    }

    @Override
    public void upsertExperience(ExperienceDocumentDTO document) {
        removeByAggregate(SearchOutboxConstant.AGGREGATE_EXPERIENCE, document.getId());
        SearchOutbox outbox = newOutbox(SearchOutboxConstant.AGGREGATE_EXPERIENCE,
                document.getId(), SearchOutboxConstant.OPERATION_UPSERT);
        try {
            outbox.setPayloadJson(objectMapper.writeValueAsString(
                    ExperienceDocumentConverter.toPayload(document)));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("面经搜索文档序列化失败", exception);
        }
        save(outbox);
    }

    @Override
    public void deleteByAggregate(int aggregateType, Long aggregateId) {
        removeByAggregate(aggregateType, aggregateId);
        save(newOutbox(aggregateType, aggregateId, SearchOutboxConstant.OPERATION_DELETE));
    }

    private void removeByAggregate(int aggregateType, Long aggregateId) {
        remove(new LambdaQueryWrapper<SearchOutbox>()
                .eq(SearchOutbox::getAggregateType, aggregateType)
                .eq(SearchOutbox::getAggregateId, aggregateId));
    }

    private SearchOutbox newOutbox(int aggregateType, Long aggregateId, int operation) {
        SearchOutbox outbox = new SearchOutbox();
        outbox.setAggregateType(aggregateType);
        outbox.setAggregateId(aggregateId);
        outbox.setOperation(operation);
        outbox.setStatus(SearchOutboxConstant.STATUS_PENDING);
        outbox.setRetryCount(SearchOutboxConstant.INITIAL_RETRY_COUNT);
        outbox.setNextRetryTime(LocalDateTime.now());
        outbox.setErrorMessage("");
        return outbox;
    }
}
