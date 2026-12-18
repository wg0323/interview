package com.javainterview.search.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.javainterview.search.constant.SearchOutboxConstant;
import com.javainterview.search.dto.ExperienceDocumentDTO;
import com.javainterview.search.dto.QuestionDocumentDTO;
import com.javainterview.search.entity.OutboxEvent;
import com.javainterview.search.mapper.OutboxEventMapper;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Outbox 写入改为 outbox_event 纯追加，不覆盖旧事件。
 */
@ExtendWith(MockitoExtension.class)
class SearchOutboxServiceImplTest {

    @Mock
    private OutboxEventMapper outboxEventMapper;

    private ObjectMapper objectMapper;

    private SearchOutboxServiceImpl service;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        service = new SearchOutboxServiceImpl(outboxEventMapper, objectMapper);
    }

    @Test
    void should_append_question_upsert_event_when_upsert_question() throws Exception {
        QuestionDocumentDTO document = new QuestionDocumentDTO();
        document.setId(1001L);
        document.setCategoryId(1002L);
        document.setTitle("Java 并发");
        document.setDifficulty(2);
        document.setType(1);
        document.setStatus(1);
        document.setTags(List.of("Java"));
        document.setAnswerText("答案摘要");

        service.upsertQuestion(document);

        ArgumentCaptor<OutboxEvent> captor = ArgumentCaptor.forClass(OutboxEvent.class);
        verify(outboxEventMapper).insert(captor.capture());
        OutboxEvent event = captor.getValue();
        assertEquals("1", event.getAggregateType());
        assertEquals(1001L, event.getAggregateId());
        assertEquals(SearchOutboxConstant.OPERATION_UPSERT, event.getOperation());
        JsonNode payload = objectMapper.readTree(event.getPayloadJson());
        assertEquals("1001", payload.path("id").asText());
        assertEquals("1002", payload.path("categoryId").asText());
        assertEquals(1, payload.path("status").asInt());
        assertEquals("Java 并发", payload.path("title").asText());
        assertTrue(payload.path("tags").isArray());
        assertEquals("答案摘要", payload.path("answerText").asText());
    }

    @Test
    void should_append_experience_upsert_event_when_upsert_experience() throws Exception {
        ExperienceDocumentDTO document = new ExperienceDocumentDTO();
        document.setId(2001L);
        document.setTitle("匿名 · Java 后端开发");
        document.setContent("正文");
        document.setCompany("");
        document.setRole("Java 后端开发");
        document.setInterviewDate("2026-11-20");
        document.setRound("二面");
        document.setResult("通过");
        document.setTags(List.of("面经"));
        document.setLikeCount(1);
        document.setCommentCount(2);
        document.setStatus(1);

        service.upsertExperience(document);

        ArgumentCaptor<OutboxEvent> captor = ArgumentCaptor.forClass(OutboxEvent.class);
        verify(outboxEventMapper).insert(captor.capture());
        OutboxEvent event = captor.getValue();
        assertEquals("2", event.getAggregateType());
        assertEquals(2001L, event.getAggregateId());
        assertEquals(SearchOutboxConstant.OPERATION_UPSERT, event.getOperation());
        JsonNode payload = objectMapper.readTree(event.getPayloadJson());
        assertEquals("2001", payload.path("id").asText());
        assertEquals("匿名 · Java 后端开发", payload.path("title").asText());
        assertEquals("", payload.path("company").asText());
        assertEquals(1, payload.path("status").asInt());
    }

    @Test
    void should_append_delete_event_without_payload_when_delete_by_aggregate() {
        service.deleteByAggregate(SearchOutboxConstant.AGGREGATE_EXPERIENCE, 3001L);

        ArgumentCaptor<OutboxEvent> captor = ArgumentCaptor.forClass(OutboxEvent.class);
        verify(outboxEventMapper).insert(captor.capture());
        OutboxEvent event = captor.getValue();
        assertEquals("2", event.getAggregateType());
        assertEquals(3001L, event.getAggregateId());
        assertEquals(SearchOutboxConstant.OPERATION_DELETE, event.getOperation());
        assertNull(event.getPayloadJson());
    }
}
