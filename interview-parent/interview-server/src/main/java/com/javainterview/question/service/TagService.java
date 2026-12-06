package com.javainterview.question.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.javainterview.question.entity.Tag;
import com.javainterview.question.vo.TagVO;
import java.util.List;

/**
 * 标签业务。
 */
public interface TagService extends IService<Tag> {

    List<TagVO> listAll();
}
