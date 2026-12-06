package com.javainterview.paper.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.javainterview.paper.dto.PaperCreateDTO;
import com.javainterview.paper.entity.Paper;
import com.javainterview.paper.vo.PaperVO;

/**
 * 题单业务：随机生成、快照落库与详情查询。
 */
public interface PaperService extends IService<Paper> {

    /**
     * 生成题单，返回题单内容与覆盖/题量标记。
     */
    PaperVO generate(PaperCreateDTO dto, Long userId);

    /**
     * 查询题单详情，题目下架时条目标记 offline。
     */
    PaperVO getDetail(Long id);
}
