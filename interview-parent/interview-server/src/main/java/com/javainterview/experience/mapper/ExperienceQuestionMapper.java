package com.javainterview.experience.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.javainterview.experience.entity.ExperienceQuestion;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;

/**
 * 面经引用题目数据访问。
 */
public interface ExperienceQuestionMapper extends BaseMapper<ExperienceQuestion> {

    /**
     * 物理删除面经引用题，编辑时整体重建。
     */
    @Delete("DELETE FROM experience_question WHERE experience_id = #{experienceId}")
    int deleteByExperienceId(@Param("experienceId") Long experienceId);
}
