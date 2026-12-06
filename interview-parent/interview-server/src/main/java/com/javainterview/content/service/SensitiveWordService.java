package com.javainterview.content.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.javainterview.content.entity.SensitiveWord;
import java.util.List;

/**
 * 敏感词业务：命中即转人工待审，词库改动在 60 秒内生效。
 */
public interface SensitiveWordService extends IService<SensitiveWord> {

    /**
     * 文本是否命中任一启用中的敏感词。
     */
    boolean contains(String text);

    /**
     * 查询全部启用中的敏感词，供后台词库页使用。
     */
    List<SensitiveWord> listEnabled();

    /**
     * 后台改动词库后立即刷新内存快照。
     */
    void refresh();

    /**
     * 物理删除敏感词，允许后续重新添加同名词。
     */
    void deletePhysical(Long id);
}
