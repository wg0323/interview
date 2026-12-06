package com.javainterview.question.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.javainterview.question.converter.QuestionConverter;
import com.javainterview.question.entity.Tag;
import com.javainterview.question.mapper.TagMapper;
import com.javainterview.question.service.TagService;
import com.javainterview.question.vo.TagVO;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 标签业务实现。
 */
@Service
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag> implements TagService {

    @Override
    public List<TagVO> listAll() {
        return lambdaQuery()
                .orderByAsc(Tag::getName)
                .list()
                .stream()
                .map(QuestionConverter::toTagVO)
                .toList();
    }
}
