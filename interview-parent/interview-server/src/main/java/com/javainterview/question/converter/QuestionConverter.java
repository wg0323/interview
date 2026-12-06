package com.javainterview.question.converter;

import com.javainterview.question.dto.QuestionSaveDTO;
import com.javainterview.question.entity.Question;
import com.javainterview.question.entity.QuestionAnswer;
import com.javainterview.question.entity.Tag;
import com.javainterview.question.vo.AdminQuestionDetailVO;
import com.javainterview.question.vo.AdminQuestionListItemVO;
import com.javainterview.question.vo.AppQuestionDetailVO;
import com.javainterview.question.vo.AppQuestionListItemVO;
import com.javainterview.question.vo.TagVO;
import java.util.List;
import org.springframework.beans.BeanUtils;

/**
 * 题目对象转换。
 */
public final class QuestionConverter {

    private QuestionConverter() {
    }

    public static Question toEntity(QuestionSaveDTO dto) {
        Question question = new Question();
        BeanUtils.copyProperties(dto, question);
        return question;
    }

    public static QuestionAnswer toAnswer(Long questionId, String answerMd, String answerText) {
        QuestionAnswer answer = new QuestionAnswer();
        answer.setQuestionId(questionId);
        answer.setAnswerMd(answerMd);
        answer.setAnswerText(answerText);
        return answer;
    }

    public static TagVO toTagVO(Tag tag) {
        TagVO vo = new TagVO();
        BeanUtils.copyProperties(tag, vo);
        return vo;
    }

    public static AppQuestionListItemVO toAppListItem(Question question, String categoryName,
                                                      List<TagVO> tags) {
        AppQuestionListItemVO vo = new AppQuestionListItemVO();
        BeanUtils.copyProperties(question, vo);
        vo.setCategoryName(categoryName);
        vo.setTags(tags);
        return vo;
    }

    public static AppQuestionDetailVO toAppDetail(Question question, String categoryName,
                                                  List<TagVO> tags, String answerMd) {
        AppQuestionDetailVO vo = new AppQuestionDetailVO();
        BeanUtils.copyProperties(question, vo);
        vo.setCategoryName(categoryName);
        vo.setTags(tags);
        vo.setAnswerMd(answerMd);
        return vo;
    }

    public static AdminQuestionListItemVO toAdminListItem(Question question, String categoryName) {
        AdminQuestionListItemVO vo = new AdminQuestionListItemVO();
        BeanUtils.copyProperties(question, vo);
        vo.setCategoryName(categoryName);
        return vo;
    }

    public static AdminQuestionDetailVO toAdminDetail(Question question, String categoryName,
                                                      List<TagVO> tags, String answerMd) {
        AdminQuestionDetailVO vo = new AdminQuestionDetailVO();
        BeanUtils.copyProperties(question, vo);
        vo.setCategoryName(categoryName);
        vo.setTags(tags);
        vo.setAnswerMd(answerMd);
        return vo;
    }
}
