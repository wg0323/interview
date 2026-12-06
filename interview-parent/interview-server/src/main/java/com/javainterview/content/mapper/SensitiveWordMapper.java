package com.javainterview.content.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.javainterview.content.entity.SensitiveWord;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;

/**
 * 敏感词表访问。
 */
public interface SensitiveWordMapper extends BaseMapper<SensitiveWord> {

    /**
     * 物理删除敏感词，避免逻辑删除记录占用 uk_word 导致无法重新添加。
     */
    @Delete("DELETE FROM sensitive_word WHERE id = #{id}")
    int physicalDeleteById(@Param("id") Long id);
}
