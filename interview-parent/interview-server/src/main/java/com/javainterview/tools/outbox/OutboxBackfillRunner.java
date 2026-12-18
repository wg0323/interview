package com.javainterview.tools.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.javainterview.experience.entity.Experience;
import com.javainterview.question.entity.Question;
import com.javainterview.search.constant.SearchOutboxConstant;
import com.javainterview.search.converter.ExperienceDocumentConverter;
import com.javainterview.search.converter.QuestionDocumentConverter;
import com.javainterview.search.dto.ExperienceDocumentDTO;
import com.javainterview.search.dto.QuestionDocumentDTO;
import com.javainterview.search.entity.OutboxEvent;
import com.javainterview.search.mapper.OutboxEventMapper;
import java.sql.Date;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 存量数据回填：把已发布题目与面经以 upsert 事件追加写入 outbox_event，由 CDC 幂等同步到 ES。
 */
@Slf4j
@Component
@Profile("backfill")
@RequiredArgsConstructor
public class OutboxBackfillRunner implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;
    private final OutboxEventMapper outboxEventMapper;
    private final ObjectMapper objectMapper;
    private final ConfigurableApplicationContext context;

    @Override
    public void run(ApplicationArguments args) {
        int exitCode = 0;
        try {
            int questions = backfillQuestions();
            int experiences = backfillExperiences();
            log.info("存量回填完成: 题目={}，已发布面经={}", questions, experiences);
        } catch (Exception exception) {
            log.error("存量回填失败", exception);
            exitCode = 1;
        }
        final int code = exitCode;
        System.exit(SpringApplication.exit(context, () -> code));
    }

    private int backfillQuestions() {
        Map<Long, List<String>> tags = questionTags();
        List<OutboxEvent> events = new ArrayList<>();
        jdbcTemplate.query("""
                SELECT q.id, q.category_id, q.title, q.difficulty, q.type, q.status,
                       a.answer_text
                FROM question q
                LEFT JOIN question_answer a ON a.question_id = q.id AND a.is_deleted = 0
                WHERE q.is_deleted = 0
                ORDER BY q.id
                """, rs -> {
            Question question = new Question();
            question.setId(rs.getLong("id"));
            question.setCategoryId(rs.getLong("category_id"));
            question.setTitle(rs.getString("title"));
            question.setDifficulty(rs.getInt("difficulty"));
            question.setType(rs.getInt("type"));
            question.setStatus(rs.getInt("status"));
            String answerText = rs.getString("answer_text");
            QuestionDocumentDTO document = QuestionDocumentConverter.toDocument(question,
                    tags.getOrDefault(question.getId(), List.of()),
                    answerText == null ? "" : answerText);
            events.add(upsertEvent(SearchOutboxConstant.AGGREGATE_QUESTION, question.getId(),
                    QuestionDocumentConverter.toPayload(document)));
        });
        events.forEach(outboxEventMapper::insert);
        return events.size();
    }

    private int backfillExperiences() {
        Map<Long, List<String>> tags = experienceTags();
        List<OutboxEvent> events = new ArrayList<>();
        jdbcTemplate.query("""
                SELECT e.id, e.company, e.is_company_anonymous, e.role, e.interview_date,
                       e.round, e.result, e.status, e.like_count, e.comment_count,
                       c.search_text
                FROM experience e
                LEFT JOIN experience_content c ON c.experience_id = e.id AND c.is_deleted = 0
                WHERE e.is_deleted = 0 AND e.status = 1
                ORDER BY e.id
                """, rs -> {
            Experience experience = new Experience();
            experience.setId(rs.getLong("id"));
            experience.setCompany(rs.getString("company"));
            experience.setIsCompanyAnonymous(rs.getInt("is_company_anonymous"));
            experience.setRole(rs.getString("role"));
            Date interviewDate = rs.getDate("interview_date");
            experience.setInterviewDate(interviewDate == null ? null : interviewDate.toLocalDate());
            experience.setRound(rs.getString("round"));
            experience.setResult(rs.getInt("result"));
            experience.setStatus(rs.getInt("status"));
            experience.setLikeCount(rs.getInt("like_count"));
            experience.setCommentCount(rs.getInt("comment_count"));
            String searchText = rs.getString("search_text");
            ExperienceDocumentDTO document = ExperienceDocumentConverter.toDocument(experience,
                    searchText == null ? "" : searchText,
                    tags.getOrDefault(experience.getId(), List.of()));
            events.add(upsertEvent(SearchOutboxConstant.AGGREGATE_EXPERIENCE, experience.getId(),
                    ExperienceDocumentConverter.toPayload(document)));
        });
        events.forEach(outboxEventMapper::insert);
        return events.size();
    }

    private Map<Long, List<String>> questionTags() {
        Map<Long, List<String>> tags = new HashMap<>();
        jdbcTemplate.query("""
                SELECT qt.question_id, t.name
                FROM question_tag qt
                JOIN tag t ON t.id = qt.tag_id
                WHERE qt.is_deleted = 0 AND t.is_deleted = 0
                ORDER BY qt.question_id, qt.id
                """, rs -> {
            tags.computeIfAbsent(rs.getLong("question_id"), key -> new ArrayList<>())
                    .add(rs.getString("name"));
        });
        return tags;
    }

    private Map<Long, List<String>> experienceTags() {
        Map<Long, List<String>> tags = new HashMap<>();
        jdbcTemplate.query("""
                SELECT et.experience_id, t.name
                FROM experience_tag et
                JOIN tag t ON t.id = et.tag_id
                WHERE et.is_deleted = 0 AND t.is_deleted = 0
                ORDER BY et.experience_id, et.id
                """, rs -> {
            tags.computeIfAbsent(rs.getLong("experience_id"), key -> new ArrayList<>())
                    .add(rs.getString("name"));
        });
        return tags;
    }

    private OutboxEvent upsertEvent(int aggregateType, Long aggregateId,
                                    Map<String, Object> payload) {
        OutboxEvent event = new OutboxEvent();
        event.setAggregateType(String.valueOf(aggregateType));
        event.setAggregateId(aggregateId);
        event.setOperation(SearchOutboxConstant.OPERATION_UPSERT);
        try {
            event.setPayloadJson(objectMapper.writeValueAsString(payload));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("回填事件序列化失败", exception);
        }
        return event;
    }
}
