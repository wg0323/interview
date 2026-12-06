package com.javainterview.question.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.javainterview.common.response.PageResult;
import com.javainterview.question.dto.AdminQuestionQueryDTO;
import com.javainterview.question.dto.AppQuestionQueryDTO;
import com.javainterview.question.dto.QuestionSaveDTO;
import com.javainterview.question.entity.Question;
import com.javainterview.question.vo.AdminQuestionDetailVO;
import com.javainterview.question.vo.AdminQuestionListItemVO;
import com.javainterview.question.vo.AppQuestionDetailVO;
import com.javainterview.question.vo.AppQuestionListItemVO;

/**
 * 题目业务，含 C 端只读与后台 CRUD。
 */
public interface QuestionService extends IService<Question> {

    PageResult<AppQuestionListItemVO> pageApp(AppQuestionQueryDTO query);

    AppQuestionDetailVO getAppDetail(Long id);

    PageResult<AdminQuestionListItemVO> pageAdmin(AdminQuestionQueryDTO query);

    AdminQuestionDetailVO getAdminDetail(Long id);

    AdminQuestionDetailVO create(QuestionSaveDTO dto);

    AdminQuestionDetailVO update(Long id, QuestionSaveDTO dto);

    void delete(Long id);
}
