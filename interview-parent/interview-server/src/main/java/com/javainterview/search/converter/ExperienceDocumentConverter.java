package com.javainterview.search.converter;

import com.javainterview.experience.entity.Experience;
import com.javainterview.search.dto.ExperienceDocumentDTO;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 面经搜索文档转换：匿名面经不写真实公司，标题用「匿名」占位。
 */
public final class ExperienceDocumentConverter {

    private static final String[] RESULT_LABELS = {"待定", "通过", "未通过"};

    private ExperienceDocumentConverter() {
    }

    public static ExperienceDocumentDTO toDocument(Experience experience, String searchText,
                                                   List<String> tags) {
        boolean anonymous = Integer.valueOf(1).equals(experience.getIsCompanyAnonymous());
        ExperienceDocumentDTO document = new ExperienceDocumentDTO();
        document.setId(experience.getId());
        document.setTitle(buildTitle(anonymous, experience.getCompany(), experience.getRole(),
                experience.getRound(), experience.getInterviewDate()));
        document.setContent(searchText);
        document.setCompany(anonymous ? "" : nullToEmpty(experience.getCompany()));
        document.setRole(nullToEmpty(experience.getRole()));
        document.setInterviewDate(experience.getInterviewDate() == null
                ? "" : experience.getInterviewDate().toString());
        document.setRound(nullToEmpty(experience.getRound()));
        document.setResult(resultLabel(experience.getResult()));
        document.setTags(tags);
        document.setLikeCount(experience.getLikeCount());
        document.setCommentCount(experience.getCommentCount());
        document.setStatus(experience.getStatus());
        return document;
    }

    public static Map<String, Object> toPayload(ExperienceDocumentDTO document) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("id", String.valueOf(document.getId()));
        payload.put("title", document.getTitle());
        payload.put("content", document.getContent());
        payload.put("company", document.getCompany());
        payload.put("role", document.getRole());
        payload.put("interviewDate", document.getInterviewDate());
        payload.put("round", document.getRound());
        payload.put("result", document.getResult());
        payload.put("tags", document.getTags());
        payload.put("likeCount", document.getLikeCount());
        payload.put("commentCount", document.getCommentCount());
        payload.put("status", document.getStatus());
        return payload;
    }

    public static String resultLabel(Integer result) {
        if (result == null || result < 0 || result >= RESULT_LABELS.length) {
            return RESULT_LABELS[0];
        }
        return RESULT_LABELS[result];
    }

    private static String buildTitle(boolean anonymous, String company, String role,
                                     String round, LocalDate interviewDate) {
        String prefix = anonymous ? "匿名" : nullToEmpty(company);
        String roleText = nullToEmpty(role);
        if (!prefix.isEmpty() && !roleText.isEmpty()) {
            return prefix + " · " + roleText;
        }
        if (!roleText.isEmpty()) {
            return roleText;
        }
        String roundText = nullToEmpty(round);
        String dateText = interviewDate == null ? "" : interviewDate.toString();
        if (!roundText.isEmpty() && !dateText.isEmpty()) {
            return roundText + " · " + dateText;
        }
        if (!roundText.isEmpty()) {
            return roundText;
        }
        return dateText;
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
