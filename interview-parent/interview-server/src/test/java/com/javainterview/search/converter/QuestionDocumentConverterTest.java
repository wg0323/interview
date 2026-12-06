package com.javainterview.search.converter;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.javainterview.question.entity.Question;
import com.javainterview.search.dto.QuestionDocumentDTO;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * 搜索文档必须带上发布状态，防止草稿/下架题被索引为可搜索。
 */
class QuestionDocumentConverterTest {

    @Test
    void should_include_status_when_converting_question() {
        Question question = new Question();
        question.setId(1L);
        question.setCategoryId(1001L);
        question.setTitle("题目");
        question.setDifficulty(1);
        question.setType(1);
        question.setStatus(1);

        QuestionDocumentDTO document = QuestionDocumentConverter.toDocument(
                question, List.of("Java"), "答案");

        assertEquals(1, document.getStatus());
        Map<String, Object> payload = QuestionDocumentConverter.toPayload(document);
        assertEquals(1, payload.get("status"));
    }
}
