package com.javainterview.search.listener;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.javainterview.search.constant.SearchIndexConstant;
import com.javainterview.search.dto.SearchBulkItem;
import com.javainterview.search.service.SearchIndexer;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * 搜索事件消费者：按 aggregate_id 幂等写入 ES，空 payload 视为删除（tombstone）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SearchEventListener {

    private final SearchIndexer searchIndexer;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "outbox.event.1")
    public void onQuestion(ConsumerRecord<String, String> record) {
        sync(SearchIndexConstant.QUESTION_INDEX, record);
    }

    @KafkaListener(topics = "outbox.event.2")
    public void onExperience(ConsumerRecord<String, String> record) {
        sync(SearchIndexConstant.EXPERIENCE_INDEX, record);
    }

    private void sync(String index, ConsumerRecord<String, String> record) {
        String id = record.key();
        searchIndexer.ensureIndices();
        if (record.value() == null) {
            searchIndexer.bulk(index, List.of(SearchBulkItem.delete(id)));
            log.debug("搜索删除事件已同步: index={}, id={}", index, id);
            return;
        }
        Map<String, Object> document;
        try {
            document = objectMapper.readValue(
                    record.value(), new TypeReference<Map<String, Object>>() {
                    });
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("搜索事件 payload 解析失败", exception);
        }
        document.put("id", id);
        document.putIfAbsent("status", 1);
        searchIndexer.bulk(index, List.of(SearchBulkItem.upsert(id, document)));
        log.debug("搜索更新事件已同步: index={}, id={}", index, id);
    }
}
