package com.javainterview.paper.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.javainterview.paper.entity.PaperItem;
import java.util.List;

/**
 * 题单条目业务。
 */
public interface PaperItemService extends IService<PaperItem> {

    /**
     * 按展示顺序查询题单全部条目。
     */
    List<PaperItem> listByPaper(Long paperId);
}
