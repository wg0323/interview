package com.javainterview.experience.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.javainterview.experience.entity.ExperienceLike;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;

/**
 * 面经点赞数据访问。
 */
public interface ExperienceLikeMapper extends BaseMapper<ExperienceLike> {

    /**
     * 物理删除点赞，避免逻辑删除记录占用联合唯一索引导致无法重新点赞。
     */
    @Delete("DELETE FROM experience_like WHERE user_id = #{userId} "
            + "AND experience_id = #{experienceId}")
    int deleteByUserAndExperience(@Param("userId") Long userId,
                                  @Param("experienceId") Long experienceId);
}
