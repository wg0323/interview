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
import java.util.Collection;
import java.util.List;

/**
 * 题目业务，含 C 端只读与后台 CRUD。
 */
public interface QuestionService extends IService<Question> {

    PageResult<AppQuestionListItemVO> pageApp(AppQuestionQueryDTO query);

    AppQuestionDetailVO getAppDetail(Long id);

    /**
     * 按分类批量查询已发布题目，仅取题单快照所需字段。
     */
    List<Question> listPublishedForPaper(Collection<Long> categoryIds);

    PageResult<AdminQuestionListItemVO> pageAdmin(AdminQuestionQueryDTO query);

    AdminQuestionDetailVO getAdminDetail(Long id);

    AdminQuestionDetailVO create(QuestionSaveDTO dto);

    AdminQuestionDetailVO update(Long id, QuestionSaveDTO dto);

    void delete(Long id);

    /**
     * 内容校对标注：1-通过，2-存疑，写审计。
     */
    void review(Long id, Integer status, String note, Long adminId, String ip);
}
