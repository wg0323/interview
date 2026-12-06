package com.javainterview.search.converter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.javainterview.experience.entity.Experience;
import com.javainterview.search.dto.ExperienceDocumentDTO;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * 面经搜索文档：匿名公司不外泄，结果转标签，空字段兜底。
 */
class ExperienceDocumentConverterTest {

    @Test
    void should_mask_company_when_anonymous() {
        Experience experience = experience("某互联网公司", 1);

        ExperienceDocumentDTO document = ExperienceDocumentConverter.toDocument(
                experience, "正文", List.of("Java"));

        assertEquals("", document.getCompany());
        assertEquals("匿名 · Java 后端开发", document.getTitle());
    }

    @Test
    void should_keep_company_when_not_anonymous() {
        Experience experience = experience("某互联网公司", 0);

        ExperienceDocumentDTO document = ExperienceDocumentConverter.toDocument(
                experience, "正文", List.of());

        assertEquals("某互联网公司", document.getCompany());
        assertEquals("某互联网公司 · Java 后端开发", document.getTitle());
    }

    @Test
    void should_fallback_to_round_and_date_when_company_and_role_absent() {
        Experience experience = experience("", 0);
        experience.setRole("");
        experience.setRound("二面");
        experience.setInterviewDate(LocalDate.of(2026, 11, 20));

        ExperienceDocumentDTO document = ExperienceDocumentConverter.toDocument(
                experience, "正文", List.of());

        assertEquals("二面 · 2026-11-20", document.getTitle());
    }

    @Test
    void should_convert_result_label_when_result_set() {
        assertEquals("待定", ExperienceDocumentConverter.resultLabel(0));
        assertEquals("通过", ExperienceDocumentConverter.resultLabel(1));
        assertEquals("未通过", ExperienceDocumentConverter.resultLabel(2));
    }

    @Test
    void should_output_string_id_in_payload() {
        Experience experience = experience("某互联网公司", 0);

        Map<String, Object> payload = ExperienceDocumentConverter.toPayload(
                ExperienceDocumentConverter.toDocument(experience, "正文", List.of()));

        assertTrue(payload.get("id") instanceof String);
        assertEquals("2129394915893608450", payload.get("id"));
        assertFalse(payload.containsKey("searchText"));
        assertEquals(1, payload.get("status"));
    }

    private Experience experience(String company, int anonymous) {
        Experience experience = new Experience();
        experience.setId(2129394915893608450L);
        experience.setCompany(company);
        experience.setIsCompanyAnonymous(anonymous);
        experience.setRole("Java 后端开发");
        experience.setRound("二面");
        experience.setInterviewDate(LocalDate.of(2026, 11, 20));
        experience.setResult(1);
        experience.setStatus(1);
        experience.setLikeCount(2);
        experience.setCommentCount(3);
        return experience;
    }
}
