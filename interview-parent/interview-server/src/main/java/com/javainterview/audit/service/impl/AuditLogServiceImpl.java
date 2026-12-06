package com.javainterview.audit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.javainterview.admin.entity.AdminUser;
import com.javainterview.admin.service.AdminUserService;
import com.javainterview.audit.dto.AdminAuditLogQueryDTO;
import com.javainterview.audit.entity.AuditLog;
import com.javainterview.audit.mapper.AuditLogMapper;
import com.javainterview.audit.service.AuditLogService;
import com.javainterview.audit.vo.AuditLogItemVO;
import com.javainterview.common.response.PageResult;
import com.javainterview.common.util.PageUtils;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 后台操作日志实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl extends ServiceImpl<AuditLogMapper, AuditLog>
        implements AuditLogService {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AdminUserService adminUserService;

    @Override
    public void record(Long adminId, String action, int targetType, Long targetId, String detail,
                       String ip) {
        AuditLog log = new AuditLog();
        log.setAdminId(adminId);
        log.setAction(action);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setDetailJson(detail);
        log.setIp(ip == null ? "" : ip);
        save(log);
    }

    @Override
    public PageResult<AuditLogItemVO> page(AdminAuditLogQueryDTO query) {
        int pageNo = PageUtils.resolvePageNo(query.getPageNo());
        int pageSize = PageUtils.resolvePageSize(query.getPageSize());
        LambdaQueryWrapper<AuditLog> wrapper = new LambdaQueryWrapper<>();
        if (query.getAdminId() != null) {
            wrapper.eq(AuditLog::getAdminId, query.getAdminId());
        }
        if (StringUtils.hasText(query.getAction())) {
            wrapper.eq(AuditLog::getAction, query.getAction());
        }
        if (query.getTargetType() != null) {
            wrapper.eq(AuditLog::getTargetType, query.getTargetType());
        }
        if (query.getTargetId() != null) {
            wrapper.eq(AuditLog::getTargetId, query.getTargetId());
        }
        wrapper.orderByDesc(AuditLog::getCreateTime).orderByDesc(AuditLog::getId);
        IPage<AuditLog> page = page(new Page<>(pageNo, pageSize), wrapper);
        Set<Long> adminIds = page.getRecords().stream()
                .map(AuditLog::getAdminId)
                .collect(Collectors.toSet());
        Map<Long, AdminUser> admins = adminIds.isEmpty() ? Map.of()
                : adminUserService.listByIds(adminIds).stream()
                        .collect(Collectors.toMap(AdminUser::getId, admin -> admin));
        List<AuditLogItemVO> records = page.getRecords().stream()
                .map(item -> toVO(item, admins.get(item.getAdminId())))
                .toList();
        return PageResult.of((int) page.getTotal(), pageNo, pageSize, records);
    }

    private AuditLogItemVO toVO(AuditLog log, AdminUser admin) {
        AuditLogItemVO vo = new AuditLogItemVO();
        vo.setId(log.getId());
        vo.setAdminId(log.getAdminId());
        vo.setAdminName(admin == null ? "" : admin.getUsername());
        vo.setAction(log.getAction());
        vo.setTargetType(log.getTargetType());
        vo.setTargetId(log.getTargetId());
        vo.setDetail(log.getDetailJson());
        vo.setIp(log.getIp());
        vo.setCreateTime(log.getCreateTime() == null ? ""
                : TIME_FORMAT.format(log.getCreateTime()));
        return vo;
    }
}
