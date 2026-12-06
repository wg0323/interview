package com.javainterview.content.service;

import com.javainterview.common.response.PageResult;
import com.javainterview.content.dto.SensitiveWordSaveDTO;
import com.javainterview.content.vo.SensitiveWordItemVO;

/**
 * 后台敏感词维护。
 */
public interface AdminSensitiveWordService {

    PageResult<SensitiveWordItemVO> page(String keyword, Integer status, Integer pageNo,
                                         Integer pageSize);

    Long create(SensitiveWordSaveDTO dto, Long adminId, String ip);

    void update(Long id, SensitiveWordSaveDTO dto, Long adminId, String ip);

    void delete(Long id, Long adminId, String ip);
}
