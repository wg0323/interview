package com.javainterview.experience.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.javainterview.experience.entity.SupplementQuestion;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;

/**
 * 补充题目数据访问。
 */
public interface SupplementQuestionMapper extends BaseMapper<SupplementQuestion> {

    /**
     * 物理删除面经的补充题目，编辑时整体重建。
     */
    @Delete("DELETE FROM supplement_question WHERE experience_id = #{experienceId}")
    int deleteByExperienceId(@Param("experienceId") Long experienceId);
}
