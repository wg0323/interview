package com.javainterview.comment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.javainterview.audit.constant.AuditTargetType;
import com.javainterview.audit.service.AuditLogService;
import com.javainterview.comment.constant.CommentStatus;
import com.javainterview.comment.constant.CommentTargetType;
import com.javainterview.comment.constant.CorrectionStatus;
import com.javainterview.comment.constant.CorrectionType;
import com.javainterview.comment.converter.CommentConverter;
import com.javainterview.comment.dto.AdminCommentQueryDTO;
import com.javainterview.comment.dto.CommentCreateDTO;
import com.javainterview.comment.dto.CommentQueryDTO;
import com.javainterview.comment.dto.MyCommentQueryDTO;
import com.javainterview.comment.entity.Comment;
import com.javainterview.comment.mapper.CommentMapper;
import com.javainterview.comment.service.CommentService;
import com.javainterview.comment.vo.AdminCommentItemVO;
import com.javainterview.comment.vo.CommentVO;
import com.javainterview.comment.vo.CorrectionGroupVO;
import com.javainterview.comment.vo.MyCommentItemVO;
import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.response.PageResult;
import com.javainterview.common.util.PageUtils;
import com.javainterview.content.enums.ContentCheckResult;
import com.javainterview.content.service.ContentSecurityService;
import com.javainterview.experience.constant.ExperienceStatus;
import com.javainterview.experience.converter.ExperienceConverter;
import com.javainterview.experience.entity.Experience;
import com.javainterview.experience.service.ExperienceService;
import com.javainterview.notification.constant.NotificationTargetType;
import com.javainterview.notification.constant.NotificationType;
import com.javainterview.notification.service.NotificationService;
import com.javainterview.question.constant.QuestionStatus;
import com.javainterview.question.entity.Question;
import com.javainterview.question.service.QuestionService;
import com.javainterview.user.entity.AppUser;
import com.javainterview.user.service.AppUserService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 评论与纠错实现：机审前置（通过即发布，命中转待审）、一级回复、纠错状态与评论数联动。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment>
        implements CommentService {

    private static final Long TOP_PARENT_ID = 0L;

    private final AppUserService appUserService;
    private final QuestionService questionService;
    private final ExperienceService experienceService;
    private final ContentSecurityService contentSecurityService;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    @Override
    public PageResult<CommentVO> pageApp(CommentQueryDTO query) {
        int pageNo = PageUtils.resolvePageNo(query.getPageNo());
        int pageSize = PageUtils.resolvePageSize(query.getPageSize());
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getTargetType, query.getTargetType())
                .eq(Comment::getTargetId, query.getTargetId())
                .eq(Comment::getParentId, TOP_PARENT_ID)
                .eq(Comment::getStatus, CommentStatus.PUBLISHED)
                .orderByDesc(Comment::getCreateTime)
                .orderByDesc(Comment::getId);
        IPage<Comment> page = page(new Page<>(pageNo, pageSize), wrapper);
        List<Comment> tops = page.getRecords();
        if (tops.isEmpty()) {
            return PageResult.of((int) page.getTotal(), pageNo, pageSize, List.of());
        }
        Set<Long> topIds = tops.stream().map(Comment::getId).collect(Collectors.toSet());
        List<Comment> replies = list(new LambdaQueryWrapper<Comment>()
                .in(Comment::getParentId, topIds)
                .eq(Comment::getStatus, CommentStatus.PUBLISHED)
                .orderByAsc(Comment::getCreateTime)
                .orderByAsc(Comment::getId));
        Map<Long, List<Comment>> repliesByParent = replies.stream()
                .collect(Collectors.groupingBy(Comment::getParentId));
        Set<Long> userIds = tops.stream().map(Comment::getUserId).collect(Collectors.toSet());
        replies.forEach(reply -> userIds.add(reply.getUserId()));
        Map<Long, AppUser> authors = usersOf(userIds);
        List<CommentVO> records = tops.stream()
                .map(top -> CommentConverter.toVO(top, authors.get(top.getUserId()),
                        repliesByParent.getOrDefault(top.getId(), List.of()).stream()
                                .map(reply -> CommentConverter.toVO(reply,
                                        authors.get(reply.getUserId()), List.of()))
                                .toList()))
                .toList();
        return PageResult.of((int) page.getTotal(), pageNo, pageSize, records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(CommentCreateDTO dto, Long userId) {
        appUserService.ensureCanPublish(userId);
        AppUser user = appUserService.getActive(userId);
        requireTargetPublished(dto.getTargetType(), dto.getTargetId());
        Long parentId = resolveParent(dto);
        boolean topLevel = TOP_PARENT_ID.equals(parentId);
        validateCorrectionType(dto, topLevel);

        String content = dto.getContent().trim();
        ContentCheckResult checkResult = contentSecurityService.checkText(user.getOpenid(), content);
        int status = checkResult == ContentCheckResult.PASS
                ? CommentStatus.PUBLISHED : CommentStatus.PENDING;

        Comment comment = new Comment();
        comment.setTargetType(dto.getTargetType());
        comment.setTargetId(dto.getTargetId());
        comment.setUserId(userId);
        comment.setParentId(parentId);
        comment.setRootId(parentId);
        comment.setCorrectionType(topLevel ? dto.getCorrectionType() : null);
        comment.setContent(content);
        comment.setStatus(status);
        comment.setCorrectionStatus(CorrectionStatus.PENDING);
        comment.setIsRisk(0);
        comment.setCreateTime(LocalDateTime.now());
        save(comment);
        if (status == CommentStatus.PUBLISHED
                && dto.getTargetType() == CommentTargetType.EXPERIENCE) {
            experienceService.changeCommentCount(dto.getTargetId(), 1);
        }
        if (status == CommentStatus.PUBLISHED && !TOP_PARENT_ID.equals(parentId)) {
            Comment parent = getById(parentId);
            if (parent != null && !parent.getUserId().equals(userId)) {
                notificationService.push(parent.getUserId(), NotificationType.COMMENT_REPLY,
                        "收到新回复", "有人回复了你的评论：" + excerpt(content),
                        dto.getTargetType(), dto.getTargetId());
            }
        }
        log.info("发表评论: commentId={}, userId={}, targetType={}, targetId={}, status={}",
                comment.getId(), userId, dto.getTargetType(), dto.getTargetId(), status);
        return comment.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, Long userId) {
        Comment comment = getById(id);
        if (comment == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "评论不存在");
        }
        if (!userId.equals(comment.getUserId())) {
            throw new BizException(ErrorCode.FORBIDDEN.getCode(), "无权删除他人评论");
        }
        hideComment(comment);
    }

    @Override
    public PageResult<MyCommentItemVO> pageMine(Long userId, MyCommentQueryDTO query) {
        int pageNo = PageUtils.resolvePageNo(query.getPageNo());
        int pageSize = PageUtils.resolvePageSize(query.getPageSize());
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getUserId, userId)
                .orderByDesc(Comment::getCreateTime)
                .orderByDesc(Comment::getId);
        IPage<Comment> page = page(new Page<>(pageNo, pageSize), wrapper);
        List<Comment> records = page.getRecords();
        if (records.isEmpty()) {
            return PageResult.of((int) page.getTotal(), pageNo, pageSize, List.of());
        }
        Map<Long, Question> questions = questionsOf(records);
        Map<Long, Experience> experiences = experiencesOf(records);
        List<MyCommentItemVO> items = records.stream()
                .map(comment -> {
                    String title = "";
                    boolean deleted = true;
                    if (comment.getTargetType() == CommentTargetType.QUESTION) {
                        Question question = questions.get(comment.getTargetId());
                        deleted = question == null
                                || !Integer.valueOf(QuestionStatus.PUBLISHED)
                                .equals(question.getStatus());
                        title = question == null ? "" : question.getTitle();
                    } else {
                        Experience experience = experiences.get(comment.getTargetId());
                        deleted = experience == null
                                || !Integer.valueOf(ExperienceStatus.PUBLISHED)
                                .equals(experience.getStatus());
                        title = experience == null ? ""
                                : ExperienceConverter.maskCompany(experience) + " · "
                                        + nullToEmpty(experience.getRole());
                    }
                    return CommentConverter.toMyItem(comment, title, deleted);
                })
                .toList();
        return PageResult.of((int) page.getTotal(), pageNo, pageSize, items);
    }

    @Override
    public PageResult<AdminCommentItemVO> pageAdmin(AdminCommentQueryDTO query) {
        int pageNo = PageUtils.resolvePageNo(query.getPageNo());
        int pageSize = PageUtils.resolvePageSize(query.getPageSize());
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        if (query.getStatus() != null) {
            wrapper.eq(Comment::getStatus, query.getStatus());
        }
        if (query.getTargetType() != null) {
            wrapper.eq(Comment::getTargetType, query.getTargetType());
        }
        if (query.getTargetId() != null) {
            wrapper.eq(Comment::getTargetId, query.getTargetId());
        }
        if (query.getCorrectionStatus() != null) {
            wrapper.eq(Comment::getCorrectionStatus, query.getCorrectionStatus())
                    .ne(Comment::getStatus, CommentStatus.DELETED);
        }
        wrapper.orderByDesc(Comment::getCreateTime).orderByDesc(Comment::getId);
        IPage<Comment> page = page(new Page<>(pageNo, pageSize), wrapper);
        Map<Long, AppUser> authors = usersOf(page.getRecords().stream()
                .map(Comment::getUserId).collect(Collectors.toSet()));
        List<AdminCommentItemVO> items = page.getRecords().stream()
                .map(comment -> CommentConverter.toAdminItem(comment,
                        authors.get(comment.getUserId())))
                .toList();
        return PageResult.of((int) page.getTotal(), pageNo, pageSize, items);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void moderate(Long id, String action, Long adminId, String ip) {
        Comment comment = getById(id);
        if (comment == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "评论不存在");
        }
        if (Integer.valueOf(CommentStatus.DELETED).equals(comment.getStatus())
                && !"delete".equals(action)) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "已删除评论不可再审核");
        }
        boolean wasPublished = Integer.valueOf(CommentStatus.PUBLISHED)
                .equals(comment.getStatus());
        switch (action) {
            case "approve" -> {
                if (wasPublished) {
                    return;
                }
                comment.setStatus(CommentStatus.PUBLISHED);
                updateById(comment);
                if (comment.getTargetType() == CommentTargetType.EXPERIENCE) {
                    experienceService.changeCommentCount(comment.getTargetId(), 1);
                }
            }
            case "risk" -> {
                if (wasPublished) {
                    return;
                }
                comment.setStatus(CommentStatus.PUBLISHED);
                comment.setIsRisk(1);
                updateById(comment);
                if (comment.getTargetType() == CommentTargetType.EXPERIENCE) {
                    experienceService.changeCommentCount(comment.getTargetId(), 1);
                }
            }
            case "delete" -> hideComment(comment);
            default -> throw new BizException(ErrorCode.BAD_REQUEST.getCode(),
                    "动作取值为 approve、delete、risk");
        }
        auditLogService.record(adminId, "comment." + action, AuditTargetType.COMMENT, id, "{}", ip);
        log.info("评论审核: commentId={}, action={}, adminId={}", id, action, adminId);
    }

    @Override
    public PageResult<CorrectionGroupVO> pageCorrections(Integer pageNo, Integer pageSize) {
        int resolvedPageNo = PageUtils.resolvePageNo(pageNo);
        int resolvedPageSize = PageUtils.resolvePageSize(pageSize);
        List<Comment> pending = list(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getTargetType, CommentTargetType.QUESTION)
                .isNotNull(Comment::getCorrectionType)
                .eq(Comment::getCorrectionStatus, CorrectionStatus.PENDING)
                .ne(Comment::getStatus, CommentStatus.DELETED));
        if (pending.isEmpty()) {
            return PageResult.of(0, resolvedPageNo, resolvedPageSize, List.of());
        }
        Map<Long, List<Comment>> byQuestion = pending.stream()
                .collect(Collectors.groupingBy(Comment::getTargetId));
        Map<Long, Question> questions = questionsOf(pending);
        List<CorrectionGroupVO> groups = new ArrayList<>();
        byQuestion.forEach((questionId, comments) -> {
            CorrectionGroupVO group = new CorrectionGroupVO();
            group.setQuestionId(questionId);
            Question question = questions.get(questionId);
            group.setQuestionTitle(question == null ? "" : question.getTitle());
            group.setPendingCount(comments.size());
            group.setLatestTime(CommentConverter.timeText(comments.stream()
                    .map(Comment::getCreateTime)
                    .filter(Objects::nonNull)
                    .max(Comparator.naturalOrder())
                    .orElse(null)));
            groups.add(group);
        });
        groups.sort(Comparator
                .comparing(CorrectionGroupVO::getPendingCount, Comparator.reverseOrder())
                .thenComparing(CorrectionGroupVO::getLatestTime, Comparator.reverseOrder()));
        int from = (resolvedPageNo - 1) * resolvedPageSize;
        if (from >= groups.size()) {
            return PageResult.of(groups.size(), resolvedPageNo, resolvedPageSize, List.of());
        }
        int to = Math.min(from + resolvedPageSize, groups.size());
        return PageResult.of(groups.size(), resolvedPageNo, resolvedPageSize,
                groups.subList(from, to));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markCorrection(Long id, Integer correctionStatus, Long adminId, String ip) {
        Comment comment = getById(id);
        if (comment == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "评论不存在");
        }
        if (comment.getTargetType() != CommentTargetType.QUESTION
                || comment.getCorrectionType() == null) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "仅题目纠错评论可标记");
        }
        if (Integer.valueOf(CommentStatus.DELETED).equals(comment.getStatus())) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "已删除评论不可标记");
        }
        comment.setCorrectionStatus(correctionStatus);
        updateById(comment);
        notificationService.push(comment.getUserId(), NotificationType.CORRECTION_STATUS,
                "纠错已处理",
                Integer.valueOf(CorrectionStatus.FIXED).equals(correctionStatus)
                        ? "你的纠错已被采纳，答案已修正。" : "你的纠错未被采纳。",
                NotificationTargetType.QUESTION, comment.getTargetId());
        auditLogService.record(adminId, "comment.correction", AuditTargetType.COMMENT, id,
                "{\"correctionStatus\":" + correctionStatus + "}", ip);
        log.info("纠错标记: commentId={}, correctionStatus={}, adminId={}",
                id, correctionStatus, adminId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void hideByReport(Long id) {
        Comment comment = getById(id);
        if (comment == null) {
            return;
        }
        hideComment(comment);
        log.info("举报自动隐藏评论: commentId={}", id);
    }

    private void hideComment(Comment comment) {
        if (Integer.valueOf(CommentStatus.DELETED).equals(comment.getStatus())) {
            return;
        }
        boolean wasPublished = Integer.valueOf(CommentStatus.PUBLISHED)
                .equals(comment.getStatus());
        comment.setStatus(CommentStatus.DELETED);
        updateById(comment);
        if (TOP_PARENT_ID.equals(comment.getParentId())) {
            lambdaUpdate()
                    .eq(Comment::getParentId, comment.getId())
                    .ne(Comment::getStatus, CommentStatus.DELETED)
                    .set(Comment::getStatus, CommentStatus.DELETED)
                    .update();
        }
        if (wasPublished && comment.getTargetType() == CommentTargetType.EXPERIENCE) {
            experienceService.changeCommentCount(comment.getTargetId(), -1);
        }
    }

    private void requireTargetPublished(Integer targetType, Long targetId) {
        if (targetType == null || targetType == CommentTargetType.QUESTION) {
            Question question = questionService.getById(targetId);
            if (question == null || !Integer.valueOf(QuestionStatus.PUBLISHED)
                    .equals(question.getStatus())) {
                throw new BizException(ErrorCode.NOT_FOUND.getCode(), "题目不存在或已下架");
            }
            return;
        }
        Experience experience = experienceService.getById(targetId);
        if (experience == null || !Integer.valueOf(ExperienceStatus.PUBLISHED)
                .equals(experience.getStatus())) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "面经不存在或已下架");
        }
    }

    private void validateCorrectionType(CommentCreateDTO dto, boolean topLevel) {
        if (dto.getTargetType() == CommentTargetType.EXPERIENCE) {
            if (dto.getCorrectionType() != null) {
                throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "面经评论不支持纠错类型");
            }
            return;
        }
        if (!topLevel) {
            return;
        }
        Integer correctionType = dto.getCorrectionType();
        if (correctionType == null) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "题目评论需选择纠错类型");
        }
        if (correctionType < CorrectionType.MIN || correctionType > CorrectionType.MAX) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "纠错类型取值 1~4");
        }
    }

    private Long resolveParent(CommentCreateDTO dto) {
        if (dto.getParentId() == null || dto.getParentId() == 0) {
            return TOP_PARENT_ID;
        }
        Comment parent = getById(dto.getParentId());
        if (parent == null || !Integer.valueOf(CommentStatus.PUBLISHED)
                .equals(parent.getStatus())) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "回复的评论不存在");
        }
        if (!Objects.equals(parent.getTargetType(), dto.getTargetType())
                || !Objects.equals(parent.getTargetId(), dto.getTargetId())) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "回复与目标不一致");
        }
        if (!TOP_PARENT_ID.equals(parent.getParentId())) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "仅支持一级回复");
        }
        return parent.getId();
    }

    private Map<Long, AppUser> usersOf(Set<Long> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        return appUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(AppUser::getId, user -> user));
    }

    private Map<Long, Question> questionsOf(List<Comment> comments) {
        Set<Long> ids = comments.stream()
                .filter(comment -> comment.getTargetType() == CommentTargetType.QUESTION)
                .map(Comment::getTargetId)
                .collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Map.of();
        }
        return questionService.listByIds(ids).stream()
                .collect(Collectors.toMap(Question::getId, question -> question));
    }

    private Map<Long, Experience> experiencesOf(List<Comment> comments) {
        Set<Long> ids = comments.stream()
                .filter(comment -> comment.getTargetType() == CommentTargetType.EXPERIENCE)
                .map(Comment::getTargetId)
                .collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Map.of();
        }
        return experienceService.listByIds(ids).stream()
                .collect(Collectors.toMap(Experience::getId, experience -> experience));
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private String excerpt(String content) {
        if (content == null) {
            return "";
        }
        return content.length() <= 80 ? content : content.substring(0, 80) + "…";
    }
}
