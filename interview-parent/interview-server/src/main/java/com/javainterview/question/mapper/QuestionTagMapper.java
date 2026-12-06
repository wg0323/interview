package com.javainterview.question.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.javainterview.question.entity.QuestionTag;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;

/**
 * 题目标签关联数据访问。
 */
public interface QuestionTagMapper extends BaseMapper<QuestionTag> {

    /**
     * 物理删除题目的标签关联，避免逻辑删除记录占用联合唯一索引。
     */
    @Delete("DELETE FROM question_tag WHERE question_id = #{questionId}")
    int deleteByQuestionId(@Param("questionId") Long questionId);
}
