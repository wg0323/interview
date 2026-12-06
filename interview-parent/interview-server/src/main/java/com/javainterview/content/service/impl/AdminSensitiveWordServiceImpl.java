package com.javainterview.content.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.javainterview.audit.constant.AuditTargetType;
import com.javainterview.audit.service.AuditLogService;
import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.response.PageResult;
import com.javainterview.common.util.PageUtils;
import com.javainterview.content.dto.SensitiveWordSaveDTO;
import com.javainterview.content.entity.SensitiveWord;
import com.javainterview.content.service.AdminSensitiveWordService;
import com.javainterview.content.service.SensitiveWordService;
import com.javainterview.content.vo.SensitiveWordItemVO;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 后台敏感词维护实现：改动后立即刷新内存快照。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminSensitiveWordServiceImpl implements AdminSensitiveWordService {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final SensitiveWordService sensitiveWordService;
    private final AuditLogService auditLogService;
    private final ObjectMapper objectMapper;

    @Override
    public PageResult<SensitiveWordItemVO> page(String keyword, Integer status, Integer pageNo,
                                                Integer pageSize) {
        int resolvedPageNo = PageUtils.resolvePageNo(pageNo);
        int resolvedPageSize = PageUtils.resolvePageSize(pageSize);
        LambdaQueryWrapper<SensitiveWord> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(SensitiveWord::getWord, keyword.trim());
        }
        if (status != null) {
            wrapper.eq(SensitiveWord::getStatus, status);
        }
        wrapper.orderByDesc(SensitiveWord::getCreateTime).orderByDesc(SensitiveWord::getId);
        IPage<SensitiveWord> page = sensitiveWordService.page(
                new Page<>(resolvedPageNo, resolvedPageSize), wrapper);
        List<SensitiveWordItemVO> records = page.getRecords().stream()
                .map(this::toVO)
                .toList();
        return PageResult.of((int) page.getTotal(), resolvedPageNo, resolvedPageSize, records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(SensitiveWordSaveDTO dto, Long adminId, String ip) {
        String word = dto.getWord().trim();
        if (exists(word, null)) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "敏感词已存在");
        }
        SensitiveWord entity = new SensitiveWord();
        entity.setWord(word);
        entity.setStatus(dto.getStatus());
        entity.setCreateTime(LocalDateTime.now());
        sensitiveWordService.save(entity);
        sensitiveWordService.refresh();
        auditLogService.record(adminId, "sensitive.create", AuditTargetType.NONE,
                entity.getId(), detail(Map.of("word", word, "status", dto.getStatus())), ip);
        log.info("新增敏感词: id={}, word={}, adminId={}", entity.getId(), word, adminId);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, SensitiveWordSaveDTO dto, Long adminId, String ip) {
        SensitiveWord entity = sensitiveWordService.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "敏感词不存在");
        }
        String word = dto.getWord().trim();
        if (exists(word, id)) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "敏感词已存在");
        }
        entity.setWord(word);
        entity.setStatus(dto.getStatus());
        sensitiveWordService.updateById(entity);
        sensitiveWordService.refresh();
        auditLogService.record(adminId, "sensitive.update", AuditTargetType.NONE, id,
                detail(Map.of("word", word, "status", dto.getStatus())), ip);
        log.info("编辑敏感词: id={}, word={}, adminId={}", id, word, adminId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, Long adminId, String ip) {
        SensitiveWord entity = sensitiveWordService.getById(id);
        if (entity == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "敏感词不存在");
        }
        sensitiveWordService.deletePhysical(id);
        auditLogService.record(adminId, "sensitive.delete", AuditTargetType.NONE, id,
                detail(Map.of("word", entity.getWord())), ip);
        log.info("删除敏感词: id={}, word={}, adminId={}", id, entity.getWord(), adminId);
    }

    private boolean exists(String word, Long excludeId) {
        LambdaQueryWrapper<SensitiveWord> wrapper = new LambdaQueryWrapper<SensitiveWord>()
                .eq(SensitiveWord::getWord, word);
        if (excludeId != null) {
            wrapper.ne(SensitiveWord::getId, excludeId);
        }
        return sensitiveWordService.count(wrapper) > 0;
    }

    private SensitiveWordItemVO toVO(SensitiveWord word) {
        SensitiveWordItemVO vo = new SensitiveWordItemVO();
        vo.setId(word.getId());
        vo.setWord(word.getWord());
        vo.setStatus(word.getStatus());
        vo.setCreateTime(word.getCreateTime() == null ? ""
                : TIME_FORMAT.format(word.getCreateTime()));
        return vo;
    }

    private String detail(Map<String, Object> detail) {
        try {
            return objectMapper.writeValueAsString(detail);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("审计日志序列化失败", exception);
        }
    }
}
