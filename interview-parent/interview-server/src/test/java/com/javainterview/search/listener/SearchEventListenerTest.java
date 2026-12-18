package com.javainterview.search.listener;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.javainterview.search.constant.SearchIndexConstant;
import com.javainterview.search.dto.SearchBulkItem;
import com.javainterview.search.service.SearchIndexer;
import java.util.List;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Kafka 搜索事件消费：upsert 对齐 id/status，tombstone 执行删除。
 */
@ExtendWith(MockitoExtension.class)
class SearchEventListenerTest {

    @Mock
    private SearchIndexer searchIndexer;

    private SearchEventListener listener;

    @BeforeEach
    void setUp() {
        listener = new SearchEventListener(searchIndexer, new ObjectMapper());
    }

    @Test
    void should_upsert_question_document_when_question_event_received() {
        ConsumerRecord<String, String> record = new ConsumerRecord<>(
                "outbox.event.1", 0, 0L, "1001", "{\"title\":\"Java 并发\"}");

        listener.onQuestion(record);

        verify(searchIndexer).ensureIndices();
        ArgumentCaptor<List<SearchBulkItem>> captor = bulkCaptor();
        verify(searchIndexer).bulk(eq(SearchIndexConstant.QUESTION_INDEX), captor.capture());
        SearchBulkItem item = captor.getValue().get(0);
        assertEquals("1001", item.id());
        assertFalse(item.delete());
        assertEquals("1001", item.document().get("id"));
        assertEquals(1, item.document().get("status"));
        assertEquals("Java 并发", item.document().get("title"));
    }

    @Test
    void should_delete_experience_document_when_tombstone_received() {
        ConsumerRecord<String, String> record = new ConsumerRecord<>(
                "outbox.event.2", 0, 0L, "2001", null);

        listener.onExperience(record);

        verify(searchIndexer).ensureIndices();
        ArgumentCaptor<List<SearchBulkItem>> captor = bulkCaptor();
        verify(searchIndexer).bulk(eq(SearchIndexConstant.EXPERIENCE_INDEX), captor.capture());
        SearchBulkItem item = captor.getValue().get(0);
        assertEquals("2001", item.id());
        assertTrue(item.delete());
    }

    @Test
    void should_fail_when_payload_invalid_json() {
        ConsumerRecord<String, String> record = new ConsumerRecord<>(
                "outbox.event.1", 0, 0L, "1001", "not-json");

        assertThrows(IllegalStateException.class, () -> listener.onQuestion(record));
    }

    @SuppressWarnings("unchecked")
    private ArgumentCaptor<List<SearchBulkItem>> bulkCaptor() {
        return ArgumentCaptor.forClass(List.class);
    }
}
