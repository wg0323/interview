package com.javainterview.search.converter;

import com.javainterview.question.entity.Question;
import com.javainterview.search.dto.QuestionDocumentDTO;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 搜索文档转换，ID 输出为字符串，与导入脚本的 payload 约定一致。
 */
public final class QuestionDocumentConverter {

    private QuestionDocumentConverter() {
    }

    public static QuestionDocumentDTO toDocument(Question question, List<String> tags,
                                                 String answerText) {
        QuestionDocumentDTO document = new QuestionDocumentDTO();
        document.setId(question.getId());
        document.setCategoryId(question.getCategoryId());
        document.setTitle(question.getTitle());
        document.setDifficulty(question.getDifficulty());
        document.setType(question.getType());
        document.setStatus(question.getStatus());
        document.setTags(tags);
        document.setAnswerText(answerText);
        return document;
    }

    public static Map<String, Object> toPayload(QuestionDocumentDTO document) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("id", String.valueOf(document.getId()));
        payload.put("categoryId", String.valueOf(document.getCategoryId()));
        payload.put("title", document.getTitle());
        payload.put("difficulty", document.getDifficulty());
        payload.put("type", document.getType());
        payload.put("status", document.getStatus());
        payload.put("tags", document.getTags());
        payload.put("answerText", document.getAnswerText());
        return payload;
    }
}
