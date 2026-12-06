package com.javainterview.paper.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.javainterview.paper.entity.PaperItem;
import com.javainterview.paper.mapper.PaperItemMapper;
import com.javainterview.paper.service.PaperItemService;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 题单条目业务实现。
 */
@Service
public class PaperItemServiceImpl extends ServiceImpl<PaperItemMapper, PaperItem>
        implements PaperItemService {

    @Override
    public List<PaperItem> listByPaper(Long paperId) {
        return lambdaQuery()
                .eq(PaperItem::getPaperId, paperId)
                .orderByAsc(PaperItem::getSort)
                .list();
    }
}
