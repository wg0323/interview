package com.javainterview.experience.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.javainterview.experience.entity.ExperienceTag;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;

/**
 * 面经标签关联数据访问。
 */
public interface ExperienceTagMapper extends BaseMapper<ExperienceTag> {

    /**
     * 物理删除面经标签，避免逻辑删除记录占用联合唯一索引。
     */
    @Delete("DELETE FROM experience_tag WHERE experience_id = #{experienceId}")
    int deleteByExperienceId(@Param("experienceId") Long experienceId);
}
