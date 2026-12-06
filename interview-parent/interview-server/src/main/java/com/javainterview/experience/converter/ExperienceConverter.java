package com.javainterview.experience.converter;

import com.javainterview.experience.entity.Experience;
import com.javainterview.experience.vo.AdminExperienceDetailVO;
import com.javainterview.experience.vo.AdminExperienceListItemVO;
import com.javainterview.experience.vo.AdminSupplementVO;
import com.javainterview.experience.vo.ExperienceDetailVO;
import com.javainterview.experience.vo.ExperienceListItemVO;
import com.javainterview.experience.vo.ExperienceQuestionVO;
import com.javainterview.experience.vo.MyExperienceItemVO;
import com.javainterview.experience.entity.SupplementQuestion;
import com.javainterview.question.vo.TagVO;
import com.javainterview.search.converter.ExperienceDocumentConverter;
import com.javainterview.user.entity.AppUser;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 面经对象转换：C 端屏蔽真实公司，后台保留原文。
 */
public final class ExperienceConverter {

    private static final String ANONYMOUS_COMPANY = "匿名";
    private static final String EMPTY_COMPANY = "未填写公司";
    private static final String DELETED_AUTHOR = "已注销用户";
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ExperienceConverter() {
    }

    public static ExperienceListItemVO toListItem(Experience experience, AppUser author,
                                                  String excerpt, int questionCount) {
        ExperienceListItemVO vo = new ExperienceListItemVO();
        fillListItem(vo, experience, author, excerpt, questionCount);
        return vo;
    }

    public static ExperienceDetailVO toDetail(Experience experience, AppUser author,
                                              String content, List<TagVO> tags,
                                              List<ExperienceQuestionVO> questions,
                                              String excerpt, int questionCount,
                                              boolean liked, boolean own) {
        ExperienceDetailVO vo = new ExperienceDetailVO();
        fillListItem(vo, experience, author, excerpt, questionCount);
        vo.setContent(content);
        vo.setTags(tags);
        vo.setQuestions(questions);
        vo.setLiked(liked);
        vo.setOwn(own);
        return vo;
    }

    public static MyExperienceItemVO toMyItem(Experience experience) {
        MyExperienceItemVO vo = new MyExperienceItemVO();
        vo.setId(experience.getId());
        vo.setCompany(maskCompany(experience));
        vo.setRole(nullToEmpty(experience.getRole()));
        vo.setInterviewDate(dateText(experience.getInterviewDate()));
        vo.setRound(nullToEmpty(experience.getRound()));
        vo.setResult(ExperienceDocumentConverter.resultLabel(experience.getResult()));
        vo.setStatus(experience.getStatus());
        vo.setRejectReason(nullToEmpty(experience.getRejectReason()));
        vo.setLikeCount(experience.getLikeCount());
        vo.setCommentCount(experience.getCommentCount());
        vo.setCreateTime(timeText(experience.getCreateTime()));
        return vo;
    }

    public static AdminExperienceListItemVO toAdminItem(Experience experience, AppUser author) {
        AdminExperienceListItemVO vo = new AdminExperienceListItemVO();
        fillAdminItem(vo, experience, author);
        return vo;
    }

    public static AdminExperienceDetailVO toAdminDetail(Experience experience, AppUser author,
                                                        String content, List<TagVO> tags,
                                                        List<ExperienceQuestionVO> questions,
                                                        List<SupplementQuestion> supplements) {
        AdminExperienceDetailVO vo = new AdminExperienceDetailVO();
        fillAdminItem(vo, experience, author);
        vo.setContent(content);
        vo.setTags(tags);
        vo.setQuestions(questions);
        vo.setSupplements(supplements.stream().map(ExperienceConverter::toSupplement).toList());
        vo.setRejectReason(nullToEmpty(experience.getRejectReason()));
        vo.setPhoneLast4(author == null ? null : author.getPhoneLast4());
        return vo;
    }

    public static AdminSupplementVO toSupplement(SupplementQuestion supplement) {
        AdminSupplementVO vo = new AdminSupplementVO();
        vo.setId(supplement.getId());
        vo.setTitle(supplement.getTitle());
        vo.setAnswerMd(supplement.getAnswerMd());
        vo.setStatus(supplement.getStatus());
        return vo;
    }

    public static String maskCompany(Experience experience) {
        if (Integer.valueOf(1).equals(experience.getIsCompanyAnonymous())) {
            return ANONYMOUS_COMPANY;
        }
        String company = nullToEmpty(experience.getCompany());
        return company.isEmpty() ? EMPTY_COMPANY : company;
    }

    public static String authorName(AppUser author) {
        if (author == null || Integer.valueOf(1).equals(author.getIsDeleted())) {
            return DELETED_AUTHOR;
        }
        return nullToEmpty(author.getNickname()).isEmpty() ? DELETED_AUTHOR : author.getNickname();
    }

    public static String authorAvatar(AppUser author) {
        if (author == null || Integer.valueOf(1).equals(author.getIsDeleted())) {
            return "";
        }
        return nullToEmpty(author.getAvatarUrl());
    }

    public static String dateText(LocalDate date) {
        return date == null ? "" : date.toString();
    }

    public static String timeText(LocalDateTime time) {
        return time == null ? "" : TIME_FORMAT.format(time);
    }

    private static void fillListItem(ExperienceListItemVO vo, Experience experience,
                                     AppUser author, String excerpt, int questionCount) {
        vo.setId(experience.getId());
        vo.setAuthorName(authorName(author));
        vo.setAvatarUrl(authorAvatar(author));
        vo.setCompany(maskCompany(experience));
        vo.setRole(nullToEmpty(experience.getRole()));
        vo.setInterviewDate(dateText(experience.getInterviewDate()));
        vo.setRound(nullToEmpty(experience.getRound()));
        vo.setResult(ExperienceDocumentConverter.resultLabel(experience.getResult()));
        vo.setExcerpt(excerpt);
        vo.setQuestionCount(questionCount);
        vo.setLikeCount(experience.getLikeCount());
        vo.setCommentCount(experience.getCommentCount());
        vo.setCreateTime(timeText(experience.getCreateTime()));
    }

    private static void fillAdminItem(AdminExperienceListItemVO vo, Experience experience,
                                      AppUser author) {
        vo.setId(experience.getId());
        vo.setUserId(experience.getUserId());
        vo.setAuthorName(authorName(author));
        vo.setCompany(nullToEmpty(experience.getCompany()));
        vo.setCompanyAnonymous(Integer.valueOf(1).equals(experience.getIsCompanyAnonymous()));
        vo.setRole(nullToEmpty(experience.getRole()));
        vo.setInterviewDate(dateText(experience.getInterviewDate()));
        vo.setRound(nullToEmpty(experience.getRound()));
        vo.setResult(ExperienceDocumentConverter.resultLabel(experience.getResult()));
        vo.setStatus(experience.getStatus());
        vo.setLikeCount(experience.getLikeCount());
        vo.setCommentCount(experience.getCommentCount());
        vo.setCreateTime(timeText(experience.getCreateTime()));
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
