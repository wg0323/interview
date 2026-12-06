package com.javainterview.search.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.javainterview.framework.config.SearchOutboxProperties;
import com.javainterview.search.constant.SearchIndexConstant;
import com.javainterview.search.constant.SearchOutboxConstant;
import com.javainterview.search.dto.SearchBulkItem;
import com.javainterview.search.entity.SearchOutbox;
import com.javainterview.search.service.SearchIndexer;
import com.javainterview.search.service.SearchOutboxService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 轮询 search_outbox，把题目/面经变更批量同步到 ES；失败按退避时间重试。
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "search.outbox", name = "enabled", havingValue = "true",
        matchIfMissing = true)
public class SearchOutboxWorker {

    private static final int ERROR_MESSAGE_MAX_LENGTH = 255;

    private final SearchOutboxService searchOutboxService;
    private final SearchIndexer searchIndexer;
    private final SearchOutboxProperties properties;
    private final ObjectMapper objectMapper;

    @Scheduled(fixedDelayString = "${search.outbox.poll-interval-ms:5000}")
    public void scheduledSync() {
        try {
            processOnce();
        } catch (Exception exception) {
            log.warn("搜索 outbox 同步轮次失败: {}", exception.getMessage());
        }
    }

    public void processOnce() {
        List<SearchOutbox> records = loadBatch();
        if (records.isEmpty()) {
            return;
        }
        searchIndexer.ensureIndices();

        Map<String, List<SearchBulkItem>> itemsByIndex = new LinkedHashMap<>();
        Map<String, List<SearchOutbox>> recordsByIndex = new LinkedHashMap<>();
        for (SearchOutbox record : records) {
            try {
                String index = resolveIndex(record);
                SearchBulkItem item = toBulkItem(record);
                itemsByIndex.computeIfAbsent(index, key -> new ArrayList<>()).add(item);
                recordsByIndex.computeIfAbsent(index, key -> new ArrayList<>()).add(record);
            } catch (Exception exception) {
                markFailed(record, exception);
            }
        }

        itemsByIndex.forEach((index, items) -> {
            List<SearchOutbox> indexRecords = recordsByIndex.getOrDefault(index, List.of());
            try {
                searchIndexer.bulk(index, items);
                indexRecords.forEach(this::markDone);
            } catch (Exception exception) {
                log.warn("ES 批量同步失败: index={}, size={}", index, items.size());
                indexRecords.forEach(record -> markFailed(record, exception));
            }
        });
    }

    private List<SearchOutbox> loadBatch() {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<SearchOutbox> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SearchOutbox::getStatus, SearchOutboxConstant.STATUS_PENDING)
                .and(condition -> condition
                        .isNull(SearchOutbox::getNextRetryTime)
                        .or()
                        .le(SearchOutbox::getNextRetryTime, now))
                .orderByAsc(SearchOutbox::getId);
        Page<SearchOutbox> page = new Page<>(1, properties.getBatchSize());
        IPage<SearchOutbox> result = searchOutboxService.page(page, wrapper);
        return result.getRecords();
    }

    private SearchBulkItem toBulkItem(SearchOutbox record) {
        String id = String.valueOf(record.getAggregateId());
        if (record.getOperation() != null
                && record.getOperation() == SearchOutboxConstant.OPERATION_DELETE) {
            return SearchBulkItem.delete(id);
        }
        if (!StringUtils.hasText(record.getPayloadJson())) {
            throw new IllegalStateException("搜索文档 payload 为空");
        }
        Map<String, Object> source;
        try {
            source = objectMapper.readValue(
                    record.getPayloadJson(), new TypeReference<Map<String, Object>>() {
                    });
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("搜索文档解析失败", exception);
        }
        source.put("id", id);
        source.putIfAbsent("status", 1);
        return SearchBulkItem.upsert(id, source);
    }

    private String resolveIndex(SearchOutbox record) {
        if (record.getAggregateType() != null
                && record.getAggregateType() == SearchOutboxConstant.AGGREGATE_EXPERIENCE) {
            return SearchIndexConstant.EXPERIENCE_INDEX;
        }
        return SearchIndexConstant.QUESTION_INDEX;
    }

    private void markDone(SearchOutbox record) {
        SearchOutbox update = new SearchOutbox();
        update.setId(record.getId());
        update.setStatus(SearchOutboxConstant.STATUS_DONE);
        update.setErrorMessage("");
        searchOutboxService.updateById(update);
    }

    private void markFailed(SearchOutbox record, Exception exception) {
        int retryCount = record.getRetryCount() == null ? 0 : record.getRetryCount();
        retryCount++;
        SearchOutbox update = new SearchOutbox();
        update.setId(record.getId());
        update.setRetryCount(retryCount);
        update.setStatus(retryCount >= properties.getMaxRetryCount()
                ? SearchOutboxConstant.STATUS_FAILED
                : SearchOutboxConstant.STATUS_PENDING);
        update.setNextRetryTime(LocalDateTime.now().plusSeconds(retryDelaySeconds(retryCount)));
        update.setErrorMessage(truncate(resolveMessage(exception)));
        searchOutboxService.updateById(update);
    }

    private long retryDelaySeconds(int retryCount) {
        return Math.min(600L, 5L * (1L << Math.min(retryCount, 6)));
    }

    private String resolveMessage(Exception exception) {
        String message = exception.getMessage();
        if (!StringUtils.hasText(message)) {
            return exception.getClass().getSimpleName();
        }
        return message;
    }

    private String truncate(String message) {
        if (message.length() <= ERROR_MESSAGE_MAX_LENGTH) {
            return message;
        }
        return message.substring(0, ERROR_MESSAGE_MAX_LENGTH);
    }
}
