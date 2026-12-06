package com.javainterview.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.javainterview.audit.constant.AuditTargetType;
import com.javainterview.audit.service.AuditLogService;
import com.javainterview.comment.entity.Comment;
import com.javainterview.comment.service.CommentService;
import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.response.PageResult;
import com.javainterview.common.util.PageUtils;
import com.javainterview.experience.entity.Experience;
import com.javainterview.experience.service.ExperienceService;
import com.javainterview.user.converter.AppUserAdminConverter;
import com.javainterview.user.dto.AdminPunishDTO;
import com.javainterview.user.dto.AdminUserQueryDTO;
import com.javainterview.user.entity.AppUser;
import com.javainterview.user.service.AppUserAdminService;
import com.javainterview.user.service.AppUserService;
import com.javainterview.user.vo.AdminAppUserDetailVO;
import com.javainterview.user.vo.AdminAppUserItemVO;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 后台用户管理实现：昵称模糊 + 手机号后四位检索，处罚写审计日志。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AppUserAdminServiceImpl implements AppUserAdminService {

    private final AppUserService appUserService;
    private final ExperienceService experienceService;
    private final CommentService commentService;
    private final AuditLogService auditLogService;
    private final ObjectMapper objectMapper;

    @Override
    public PageResult<AdminAppUserItemVO> page(AdminUserQueryDTO query) {
        int pageNo = PageUtils.resolvePageNo(query.getPageNo());
        int pageSize = PageUtils.resolvePageSize(query.getPageSize());
        LambdaQueryWrapper<AppUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(condition -> condition
                    .like(AppUser::getNickname, keyword)
                    .or()
                    .eq(AppUser::getPhoneLast4, keyword));
        }
        if (query.getStatus() != null) {
            wrapper.eq(AppUser::getStatus, query.getStatus());
        }
        wrapper.orderByDesc(AppUser::getCreateTime).orderByDesc(AppUser::getId);
        IPage<AppUser> page = appUserService.page(new Page<>(pageNo, pageSize), wrapper);
        List<AdminAppUserItemVO> records = page.getRecords().stream()
                .map(AppUserAdminConverter::toItem)
                .toList();
        return PageResult.of((int) page.getTotal(), pageNo, pageSize, records);
    }

    @Override
    public AdminAppUserDetailVO getDetail(Long id) {
        AppUser user = requireUser(id);
        long experienceCount = experienceService.count(
                new LambdaQueryWrapper<Experience>().eq(Experience::getUserId, id));
        long commentCount = commentService.count(
                new LambdaQueryWrapper<Comment>().eq(Comment::getUserId, id));
        return AppUserAdminConverter.toDetail(user, experienceCount, commentCount);
    }

    @Override
    public void punish(Long id, AdminPunishDTO dto, Long adminId, String ip) {
        requireUser(id);
        appUserService.punish(id, dto.getType());
        auditLogService.record(adminId, "user.punish", AuditTargetType.USER, id,
                detail(Map.of("type", dto.getType(),
                        "reason", dto.getReason() == null ? "" : dto.getReason())), ip);
        log.info("后台处罚用户: userId={}, type={}, adminId={}", id, dto.getType(), adminId);
    }

    private AppUser requireUser(Long id) {
        AppUser user = appUserService.getById(id);
        if (user == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "用户不存在");
        }
        return user;
    }

    private String detail(Map<String, Object> detail) {
        try {
            return objectMapper.writeValueAsString(detail);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("审计日志序列化失败", exception);
        }
    }
}
