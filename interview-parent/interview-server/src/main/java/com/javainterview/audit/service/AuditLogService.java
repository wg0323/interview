package com.javainterview.audit.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.javainterview.audit.dto.AdminAuditLogQueryDTO;
import com.javainterview.audit.entity.AuditLog;
import com.javainterview.audit.vo.AuditLogItemVO;
import com.javainterview.common.response.PageResult;

/**
 * 后台操作日志：每次管理动作写一条，供合规追溯。
 */
public interface AuditLogService extends IService<AuditLog> {

    /**
     * 记录一次管理动作。
     */
    void record(Long adminId, String action, int targetType, Long targetId, String detail,
                String ip);

    /**
     * 后台分页查询操作日志。
     */
    PageResult<AuditLogItemVO> page(AdminAuditLogQueryDTO query);
}
