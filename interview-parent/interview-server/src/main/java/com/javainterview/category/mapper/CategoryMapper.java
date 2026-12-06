package com.javainterview.category.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.javainterview.category.entity.Category;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;

/**
 * 分类数据访问。
 */
public interface CategoryMapper extends BaseMapper<Category> {

    /**
     * 物理删除分类：uk_name 不含 is_deleted，逻辑删除会导致同名分类无法重建。
     */
    @Delete("DELETE FROM category WHERE id = #{id}")
    int physicalDeleteById(@Param("id") Long id);
}
