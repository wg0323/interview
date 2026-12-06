package com.javainterview.question.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.javainterview.question.dto.CategoryQuestionCountDTO;
import com.javainterview.question.entity.Question;
import java.util.List;

/**
 * 题目数据访问。
 */
public interface QuestionMapper extends BaseMapper<Question> {

    /**
     * 统计各分类已发布题目数量。
     */
    List<CategoryQuestionCountDTO> countPublishedByCategory();
}
