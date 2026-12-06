package com.javainterview.report.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.javainterview.audit.constant.AuditTargetType;
import com.javainterview.audit.service.AuditLogService;
import com.javainterview.comment.constant.CommentStatus;
import com.javainterview.comment.entity.Comment;
import com.javainterview.comment.service.CommentService;
import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.response.PageResult;
import com.javainterview.common.util.PageUtils;
import com.javainterview.experience.constant.ExperienceStatus;
import com.javainterview.experience.entity.Experience;
import com.javainterview.experience.service.ExperienceService;
import com.javainterview.notification.constant.NotificationTargetType;
import com.javainterview.notification.constant.NotificationType;
import com.javainterview.notification.service.NotificationService;
import com.javainterview.report.constant.ReportReasonType;
import com.javainterview.report.constant.ReportStatus;
import com.javainterview.report.constant.ReportTargetType;
import com.javainterview.report.converter.ReportConverter;
import com.javainterview.report.dto.AdminReportQueryDTO;
import com.javainterview.report.dto.ReportCreateDTO;
import com.javainterview.report.dto.ReportHandleDTO;
import com.javainterview.report.entity.Report;
import com.javainterview.report.mapper.ReportMapper;
import com.javainterview.report.service.ReportService;
import com.javainterview.report.vo.ReportItemVO;
import com.javainterview.user.entity.AppUser;
import com.javainterview.user.service.AppUserService;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 举报实现：目标快照、24 小时去重、违法违规即隐藏、处置通知与处罚。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportServiceImpl extends ServiceImpl<ReportMapper, Report> implements ReportService {

    private static final long DUPLICATE_WINDOW_HOURS = 24;

    private final ExperienceService experienceService;
    private final CommentService commentService;
    private final AppUserService appUserService;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(ReportCreateDTO dto, Long reporterId) {
        TargetInfo target = resolveTarget(dto.getTargetType(), dto.getTargetId());
        if (hasRecentReport(reporterId, dto.getTargetType(), dto.getTargetId())) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "24 小时内已举报过该内容");
        }
        Report report = new Report();
        report.setReporterId(reporterId);
        report.setTargetType(dto.getTargetType());
        report.setTargetId(dto.getTargetId());
        report.setReasonType(dto.getReasonType());
        report.setReasonText(dto.getReasonText() == null ? "" : dto.getReasonText().trim());
        report.setSnapshotJson(snapshot(dto.getTargetType(), dto.getTargetId()));
        report.setStatus(ReportStatus.PENDING);
        report.setCreateTime(LocalDateTime.now());
        save(report);
        if (dto.getReasonType() == ReportReasonType.ILLEGAL) {
            hideTarget(dto.getTargetType(), dto.getTargetId());
            log.info("违法违规举报自动隐藏: reportId={}, targetType={}, targetId={}",
                    report.getId(), dto.getTargetType(), dto.getTargetId());
        }
        log.info("提交举报: reportId={}, reporterId={}, targetType={}, targetId={}",
                report.getId(), reporterId, dto.getTargetType(), dto.getTargetId());
        return report.getId();
    }

    @Override
    public PageResult<ReportItemVO> pageAdmin(AdminReportQueryDTO query) {
        int pageNo = PageUtils.resolvePageNo(query.getPageNo());
        int pageSize = PageUtils.resolvePageSize(query.getPageSize());
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        if (query.getStatus() != null) {
            wrapper.eq(Report::getStatus, query.getStatus());
        }
        wrapper.orderByDesc(Report::getCreateTime).orderByDesc(Report::getId);
        IPage<Report> page = page(new Page<>(pageNo, pageSize), wrapper);
        Set<Long> reporterIds = page.getRecords().stream()
                .map(Report::getReporterId)
                .collect(Collectors.toSet());
        Map<Long, AppUser> reporters = reporterIds.isEmpty() ? Map.of()
                : appUserService.listByIds(reporterIds).stream()
                        .collect(Collectors.toMap(AppUser::getId, user -> user));
        List<ReportItemVO> items = page.getRecords().stream()
                .map(report -> ReportConverter.toVO(report,
                        reporterName(reporters.get(report.getReporterId()))))
                .toList();
        return PageResult.of((int) page.getTotal(), pageNo, pageSize, items);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(Long id, ReportHandleDTO dto, Long adminId, String ip) {
        Report report = getById(id);
        if (report == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "举报不存在");
        }
        if (!Integer.valueOf(ReportStatus.PENDING).equals(report.getStatus())) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "该举报已处理");
        }
        boolean dispose = "dispose".equals(dto.getAction());
        Long ownerId = ownerOf(report.getTargetType(), report.getTargetId());
        if (dispose) {
            if (Boolean.TRUE.equals(dto.getHideTarget())) {
                hideTarget(report.getTargetType(), report.getTargetId());
            }
            if (StringUtils.hasText(dto.getPunishType()) && ownerId != null) {
                appUserService.punish(ownerId, dto.getPunishType());
                auditLogService.record(adminId, "user.punish", AuditTargetType.USER, ownerId,
                        auditDetail(Map.of("type", dto.getPunishType(),
                                "reason", dto.getPunishReason() == null ? "" : dto.getPunishReason())),
                        ip);
            }
            report.setStatus(ReportStatus.DISPOSED);
        } else {
            report.setStatus(ReportStatus.REJECTED);
        }
        report.setHandledBy(adminId);
        report.setHandledTime(LocalDateTime.now());
        updateById(report);
        notificationService.push(report.getReporterId(), NotificationType.REPORT_RESULT,
                dispose ? "举报已处理" : "举报未通过",
                dispose ? "你举报的内容已处置，感谢你的反馈。" : "经核实，本次举报不成立。",
                NotificationTargetType.NONE, null);
        auditLogService.record(adminId, "report." + dto.getAction(), AuditTargetType.REPORT, id,
                auditDetail(Map.of("action", dto.getAction(),
                        "punishType", dto.getPunishType() == null ? "" : dto.getPunishType())),
                ip);
        log.info("举报处置: reportId={}, action={}, adminId={}", id, dto.getAction(), adminId);
    }

    private TargetInfo resolveTarget(int targetType, Long targetId) {
        if (targetType == ReportTargetType.EXPERIENCE) {
            Experience experience = experienceService.getById(targetId);
            if (experience == null || !Integer.valueOf(ExperienceStatus.PUBLISHED)
                    .equals(experience.getStatus())) {
                throw new BizException(ErrorCode.NOT_FOUND.getCode(), "举报内容不存在或已下架");
            }
            return new TargetInfo(experience.getUserId());
        }
        Comment comment = commentService.getById(targetId);
        if (comment == null || !Integer.valueOf(CommentStatus.PUBLISHED)
                .equals(comment.getStatus())) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "举报内容不存在或已删除");
        }
        return new TargetInfo(comment.getUserId());
    }

    private boolean hasRecentReport(Long reporterId, int targetType, Long targetId) {
        return count(new LambdaQueryWrapper<Report>()
                .eq(Report::getReporterId, reporterId)
                .eq(Report::getTargetType, targetType)
                .eq(Report::getTargetId, targetId)
                .ge(Report::getCreateTime,
                        LocalDateTime.now().minusHours(DUPLICATE_WINDOW_HOURS))) > 0;
    }

    private String snapshot(int targetType, Long targetId) {
        Map<String, Object> snapshot = new LinkedHashMap<>();
        snapshot.put("targetType", targetType);
        snapshot.put("targetId", String.valueOf(targetId));
        if (targetType == ReportTargetType.EXPERIENCE) {
            Experience experience = experienceService.getById(targetId);
            if (experience != null) {
                snapshot.put("company", experience.getCompany());
                snapshot.put("companyAnonymous", experience.getIsCompanyAnonymous());
                snapshot.put("role", experience.getRole());
            }
        } else {
            Comment comment = commentService.getById(targetId);
            if (comment != null) {
                snapshot.put("content", comment.getContent());
                snapshot.put("authorId", String.valueOf(comment.getUserId()));
            }
        }
        try {
            return objectMapper.writeValueAsString(snapshot);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("举报快照序列化失败", exception);
        }
    }

    private void hideTarget(int targetType, Long targetId) {
        if (targetType == ReportTargetType.EXPERIENCE) {
            experienceService.hideByReport(targetId);
            return;
        }
        commentService.hideByReport(targetId);
    }

    private Long ownerOf(int targetType, Long targetId) {
        if (targetType == ReportTargetType.EXPERIENCE) {
            Experience experience = experienceService.getById(targetId);
            return experience == null ? null : experience.getUserId();
        }
        Comment comment = commentService.getById(targetId);
        return comment == null ? null : comment.getUserId();
    }

    private String reporterName(AppUser reporter) {
        if (reporter == null) {
            return null;
        }
        return reporter.getNickname();
    }

    private String auditDetail(Map<String, Object> detail) {
        try {
            return objectMapper.writeValueAsString(detail);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("审计日志序列化失败", exception);
        }
    }

    private record TargetInfo(Long ownerId) {
    }
}
