package com.javainterview.search.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.javainterview.search.dto.ExperienceDocumentDTO;
import com.javainterview.search.dto.QuestionDocumentDTO;
import com.javainterview.search.entity.SearchOutbox;

/**
 * 搜索 Outbox 写入，保证 DB 写操作与 ES 同步解耦。
 */
public interface SearchOutboxService extends IService<SearchOutbox> {

    void upsertQuestion(QuestionDocumentDTO document);

    void upsertExperience(ExperienceDocumentDTO document);

    void deleteByAggregate(int aggregateType, Long aggregateId);
}
