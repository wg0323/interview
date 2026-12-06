package com.javainterview.experience.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.javainterview.audit.constant.AuditTargetType;
import com.javainterview.audit.service.AuditLogService;
import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.response.PageResult;
import com.javainterview.common.util.PageUtils;
import com.javainterview.experience.constant.ExperienceStatus;
import com.javainterview.experience.constant.SupplementStatus;
import com.javainterview.experience.converter.ExperienceConverter;
import com.javainterview.experience.dto.AdminExperienceQueryDTO;
import com.javainterview.experience.dto.ExperienceQueryDTO;
import com.javainterview.experience.dto.ExperienceSaveDTO;
import com.javainterview.experience.dto.MyExperienceQueryDTO;
import com.javainterview.experience.entity.Experience;
import com.javainterview.experience.entity.ExperienceContent;
import com.javainterview.experience.entity.ExperienceLike;
import com.javainterview.experience.entity.ExperienceQuestion;
import com.javainterview.experience.entity.ExperienceTag;
import com.javainterview.experience.entity.SupplementQuestion;
import com.javainterview.experience.mapper.ExperienceContentMapper;
import com.javainterview.experience.mapper.ExperienceLikeMapper;
import com.javainterview.experience.mapper.ExperienceMapper;
import com.javainterview.experience.mapper.ExperienceQuestionMapper;
import com.javainterview.experience.mapper.ExperienceTagMapper;
import com.javainterview.experience.mapper.SupplementQuestionMapper;
import com.javainterview.experience.service.ExperienceService;
import com.javainterview.experience.vo.AdminExperienceDetailVO;
import com.javainterview.experience.vo.AdminExperienceListItemVO;
import com.javainterview.experience.vo.ExperienceDetailVO;
import com.javainterview.experience.vo.ExperienceLikeVO;
import com.javainterview.experience.vo.ExperienceListItemVO;
import com.javainterview.experience.vo.ExperienceQuestionVO;
import com.javainterview.experience.vo.MyExperienceItemVO;
import com.javainterview.notification.constant.NotificationTargetType;
import com.javainterview.notification.constant.NotificationType;
import com.javainterview.notification.service.NotificationService;
import com.javainterview.question.constant.QuestionStatus;
import com.javainterview.question.entity.Question;
import com.javainterview.question.entity.Tag;
import com.javainterview.question.service.QuestionService;
import com.javainterview.question.service.TagService;
import com.javainterview.question.vo.TagVO;
import com.javainterview.search.constant.SearchOutboxConstant;
import com.javainterview.search.converter.ExperienceDocumentConverter;
import com.javainterview.search.dto.ExperienceDocumentDTO;
import com.javainterview.search.service.SearchOutboxService;
import com.javainterview.user.entity.AppUser;
import com.javainterview.user.service.AppUserService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 面经业务实现：先审后发、匿名展示、点赞计数、ES 文档与审计日志。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExperienceServiceImpl extends ServiceImpl<ExperienceMapper, Experience>
        implements ExperienceService {

    private static final String SORT_LATEST = "latest";
    private static final String SORT_HOT = "hot";
    private static final int EXCERPT_LENGTH = 100;
    private static final int REJECT_REASON_MAX_LENGTH = 255;

    private final ExperienceContentMapper contentMapper;
    private final ExperienceQuestionMapper questionMapper;
    private final SupplementQuestionMapper supplementMapper;
    private final ExperienceTagMapper tagMapper;
    private final ExperienceLikeMapper likeMapper;
    private final AppUserService appUserService;
    private final TagService tagService;
    private final QuestionService questionService;
    private final SearchOutboxService searchOutboxService;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    @Override
    public PageResult<ExperienceListItemVO> pageApp(ExperienceQueryDTO query) {
        int pageNo = PageUtils.resolvePageNo(query.getPageNo());
        int pageSize = PageUtils.resolvePageSize(query.getPageSize());
        LambdaQueryWrapper<Experience> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Experience::getStatus, ExperienceStatus.PUBLISHED);
        if (query.getTagId() != null) {
            List<Long> ids = experienceIdsByTag(query.getTagId());
            if (ids.isEmpty()) {
                return PageResult.of(0, pageNo, pageSize, List.of());
            }
            wrapper.in(Experience::getId, ids);
        }
        applySort(wrapper, query.getSort());
        IPage<Experience> page = page(new Page<>(pageNo, pageSize), wrapper);
        return toListPage(page, pageNo, pageSize);
    }

    @Override
    public ExperienceDetailVO getAppDetail(Long id, Long viewerUserId) {
        Experience experience = requirePublished(id);
        ExperienceContent content = contentOf(id);
        String contentText = content == null ? "" : content.getContent();
        List<ExperienceQuestionVO> questions = questionsOf(id);
        boolean liked = viewerUserId != null && likeExists(viewerUserId, id);
        boolean own = viewerUserId != null && viewerUserId.equals(experience.getUserId());
        return ExperienceConverter.toDetail(experience, getUser(experience.getUserId()), contentText,
                tagsOf(List.of(id)).getOrDefault(id, List.of()), questions,
                excerpt(contentText), questions.size(), liked, own);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(ExperienceSaveDTO dto, Long userId) {
        appUserService.ensureCanPublish(userId);
        Experience experience = new Experience();
        fillFields(experience, dto);
        experience.setUserId(userId);
        experience.setStatus(ExperienceStatus.PENDING);
        experience.setRejectReason("");
        experience.setLikeCount(0);
        experience.setCommentCount(0);
        experience.setCreateTime(LocalDateTime.now());
        save(experience);
        saveContent(experience.getId(), dto.getContent());
        saveRelations(experience.getId(), dto, userId);
        log.info("发布面经: experienceId={}, userId={}", experience.getId(), userId);
        return experience.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, ExperienceSaveDTO dto, Long userId) {
        Experience experience = requireOwn(id, userId);
        if (Integer.valueOf(ExperienceStatus.PUBLISHED).equals(experience.getStatus())
                || Integer.valueOf(ExperienceStatus.OFFLINE).equals(experience.getStatus())) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(),
                    "已发布或已下架的面经不可编辑，请删除后重新发布");
        }
        fillFields(experience, dto);
        experience.setStatus(ExperienceStatus.PENDING);
        experience.setRejectReason("");
        updateById(experience);
        saveContent(id, dto.getContent());
        clearRelations(id);
        saveRelations(id, dto, userId);
        log.info("编辑面经: experienceId={}, userId={}", id, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, Long userId) {
        Experience experience = requireOwn(id, userId);
        lambdaUpdate()
                .eq(Experience::getId, id)
                .set(Experience::getIsDeleted, 1)
                .set(Experience::getStatus, ExperienceStatus.OFFLINE)
                .update();
        if (Integer.valueOf(ExperienceStatus.PUBLISHED).equals(experience.getStatus())) {
            searchOutboxService.deleteByAggregate(SearchOutboxConstant.AGGREGATE_EXPERIENCE, id);
        }
        log.info("删除面经: experienceId={}, userId={}", id, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExperienceLikeVO like(Long id, Long userId) {
        Experience experience = requirePublished(id);
        if (userId.equals(experience.getUserId())) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "不能给自己的面经点赞");
        }
        if (likeExists(userId, id)) {
            return likeVO(true, experience);
        }
        ExperienceLike like = new ExperienceLike();
        like.setUserId(userId);
        like.setExperienceId(id);
        try {
            likeMapper.insert(like);
        } catch (DuplicateKeyException exception) {
            return likeVO(true, experience);
        }
        lambdaUpdate()
                .eq(Experience::getId, id)
                .setSql("like_count = like_count + 1")
                .update();
        experience.setLikeCount(nullToZero(experience.getLikeCount()) + 1);
        enqueueUpsert(experience);
        return likeVO(true, experience);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExperienceLikeVO unlike(Long id, Long userId) {
        Experience experience = requirePublished(id);
        int deleted = likeMapper.deleteByUserAndExperience(userId, id);
        if (deleted == 0) {
            return likeVO(false, experience);
        }
        lambdaUpdate()
                .eq(Experience::getId, id)
                .gt(Experience::getLikeCount, 0)
                .setSql("like_count = like_count - 1")
                .update();
        experience.setLikeCount(Math.max(0, nullToZero(experience.getLikeCount()) - 1));
        enqueueUpsert(experience);
        return likeVO(false, experience);
    }

    @Override
    public PageResult<MyExperienceItemVO> pageMine(Long userId, MyExperienceQueryDTO query) {
        int pageNo = PageUtils.resolvePageNo(query.getPageNo());
        int pageSize = PageUtils.resolvePageSize(query.getPageSize());
        checkStatusRange(query.getStatus());
        LambdaQueryWrapper<Experience> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Experience::getUserId, userId);
        if (query.getStatus() != null) {
            wrapper.eq(Experience::getStatus, query.getStatus());
        }
        wrapper.orderByDesc(Experience::getCreateTime).orderByDesc(Experience::getId);
        IPage<Experience> page = page(new Page<>(pageNo, pageSize), wrapper);
        List<MyExperienceItemVO> records = page.getRecords().stream()
                .map(ExperienceConverter::toMyItem)
                .toList();
        return PageResult.of((int) page.getTotal(), pageNo, pageSize, records);
    }

    @Override
    public PageResult<AdminExperienceListItemVO> pageAdmin(AdminExperienceQueryDTO query) {
        int pageNo = PageUtils.resolvePageNo(query.getPageNo());
        int pageSize = PageUtils.resolvePageSize(query.getPageSize());
        checkStatusRange(query.getStatus());
        LambdaQueryWrapper<Experience> wrapper = new LambdaQueryWrapper<>();
        if (query.getStatus() != null) {
            wrapper.eq(Experience::getStatus, query.getStatus());
        }
        wrapper.orderByDesc(Experience::getCreateTime).orderByDesc(Experience::getId);
        IPage<Experience> page = page(new Page<>(pageNo, pageSize), wrapper);
        Map<Long, AppUser> authors = usersOf(page.getRecords().stream()
                .map(Experience::getUserId)
                .collect(Collectors.toSet()));
        List<AdminExperienceListItemVO> records = page.getRecords().stream()
                .map(experience -> ExperienceConverter.toAdminItem(
                        experience, authors.get(experience.getUserId())))
                .toList();
        return PageResult.of((int) page.getTotal(), pageNo, pageSize, records);
    }

    @Override
    public AdminExperienceDetailVO getAdminDetail(Long id) {
        Experience experience = getById(id);
        if (experience == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "面经不存在");
        }
        ExperienceContent content = contentOf(id);
        List<SupplementQuestion> supplements = supplementsOf(id);
        Map<Long, SupplementQuestion> supplementMap = supplements.stream()
                .collect(Collectors.toMap(SupplementQuestion::getId, supplement -> supplement));
        return ExperienceConverter.toAdminDetail(experience, getUser(experience.getUserId()),
                content == null ? "" : content.getContent(),
                tagsOf(List.of(id)).getOrDefault(id, List.of()),
                questionsOf(id, supplementMap), supplements);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id, Long adminId, String ip) {
        Experience experience = requireStatus(id, ExperienceStatus.PENDING, "仅待审面经可通过");
        experience.setStatus(ExperienceStatus.PUBLISHED);
        experience.setRejectReason("");
        updateById(experience);
        enqueueUpsert(experience);
        notificationService.push(experience.getUserId(), NotificationType.EXPERIENCE_AUDIT,
                "面经已发布", "你的面经已通过审核，可在面经列表查看。",
                NotificationTargetType.EXPERIENCE, id);
        auditLogService.record(adminId, "experience.approve", AuditTargetType.EXPERIENCE, id,
                "{}", ip);
        log.info("面经审核通过: experienceId={}, adminId={}", id, adminId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(Long id, String reason, Long adminId, String ip) {
        if (!StringUtils.hasText(reason)) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "驳回原因不能为空");
        }
        String trimmed = reason.trim();
        if (trimmed.length() > REJECT_REASON_MAX_LENGTH) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(),
                    "驳回原因最多 " + REJECT_REASON_MAX_LENGTH + " 个字符");
        }
        Experience experience = requireStatus(id, ExperienceStatus.PENDING, "仅待审面经可驳回");
        experience.setStatus(ExperienceStatus.REJECTED);
        experience.setRejectReason(trimmed);
        updateById(experience);
        notificationService.push(experience.getUserId(), NotificationType.EXPERIENCE_AUDIT,
                "面经被驳回", "原因：" + trimmed, NotificationTargetType.EXPERIENCE, id);
        auditLogService.record(adminId, "experience.reject", AuditTargetType.EXPERIENCE, id,
                auditDetail(Map.of("reason", trimmed)), ip);
        log.info("面经驳回: experienceId={}, adminId={}", id, adminId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void offline(Long id, Long adminId, String ip) {
        Experience experience = requireStatus(id, ExperienceStatus.PUBLISHED, "仅已发布面经可下架");
        experience.setStatus(ExperienceStatus.OFFLINE);
        updateById(experience);
        searchOutboxService.deleteByAggregate(SearchOutboxConstant.AGGREGATE_EXPERIENCE, id);
        auditLogService.record(adminId, "experience.offline", AuditTargetType.EXPERIENCE, id,
                "{}", ip);
        log.info("面经下架: experienceId={}, adminId={}", id, adminId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeCommentCount(Long experienceId, int delta) {
        Experience experience = getById(experienceId);
        if (experience == null) {
            return;
        }
        if (delta > 0) {
            lambdaUpdate()
                    .eq(Experience::getId, experienceId)
                    .setSql("comment_count = comment_count + 1")
                    .update();
        } else {
            lambdaUpdate()
                    .eq(Experience::getId, experienceId)
                    .gt(Experience::getCommentCount, 0)
                    .setSql("comment_count = comment_count - 1")
                    .update();
        }
        Experience refreshed = getById(experienceId);
        if (refreshed != null
                && Integer.valueOf(ExperienceStatus.PUBLISHED).equals(refreshed.getStatus())) {
            enqueueUpsert(refreshed);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void hideByReport(Long id) {
        Experience experience = getById(id);
        if (experience == null
                || !Integer.valueOf(ExperienceStatus.PUBLISHED).equals(experience.getStatus())) {
            return;
        }
        experience.setStatus(ExperienceStatus.OFFLINE);
        updateById(experience);
        searchOutboxService.deleteByAggregate(SearchOutboxConstant.AGGREGATE_EXPERIENCE, id);
        log.info("举报自动下架面经: experienceId={}", id);
    }

    private PageResult<ExperienceListItemVO> toListPage(IPage<Experience> page, int pageNo,
                                                        int pageSize) {
        List<Experience> records = page.getRecords();
        if (records.isEmpty()) {
            return PageResult.of((int) page.getTotal(), pageNo, pageSize, List.of());
        }
        Set<Long> ids = records.stream().map(Experience::getId).collect(Collectors.toSet());
        Map<Long, AppUser> authors = usersOf(records.stream()
                .map(Experience::getUserId)
                .collect(Collectors.toSet()));
        Map<Long, String> contents = contentsOf(ids);
        Map<Long, Integer> counts = questionCounts(ids);
        List<ExperienceListItemVO> items = records.stream()
                .map(experience -> ExperienceConverter.toListItem(experience,
                        authors.get(experience.getUserId()),
                        excerpt(contents.getOrDefault(experience.getId(), "")),
                        counts.getOrDefault(experience.getId(), 0)))
                .toList();
        return PageResult.of((int) page.getTotal(), pageNo, pageSize, items);
    }

    private void applySort(LambdaQueryWrapper<Experience> wrapper, String sort) {
        String resolved = StringUtils.hasText(sort) ? sort : SORT_LATEST;
        if (SORT_LATEST.equals(resolved)) {
            wrapper.orderByDesc(Experience::getCreateTime).orderByDesc(Experience::getId);
            return;
        }
        if (SORT_HOT.equals(resolved)) {
            wrapper.last("ORDER BY (like_count + comment_count) DESC, id DESC");
            return;
        }
        throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "sort 取值为 latest 或 hot");
    }

    private List<Long> experienceIdsByTag(Long tagId) {
        return tagMapper.selectList(new LambdaQueryWrapper<ExperienceTag>()
                        .eq(ExperienceTag::getTagId, tagId))
                .stream()
                .map(ExperienceTag::getExperienceId)
                .toList();
    }

    private void fillFields(Experience experience, ExperienceSaveDTO dto) {
        experience.setCompany(nullToEmpty(dto.getCompany()).trim());
        experience.setIsCompanyAnonymous(Boolean.TRUE.equals(dto.getCompanyAnonymous()) ? 1 : 0);
        experience.setRole(dto.getRole().trim());
        experience.setInterviewDate(dto.getInterviewDate());
        experience.setRound(dto.getRound().trim());
        experience.setResult(dto.getResult() == null ? 0 : dto.getResult());
    }

    private void saveContent(Long experienceId, String content) {
        ExperienceContent existing = contentOf(experienceId);
        if (existing == null) {
            ExperienceContent entity = new ExperienceContent();
            entity.setExperienceId(experienceId);
            entity.setContent(content);
            entity.setSearchText(content);
            contentMapper.insert(entity);
            return;
        }
        existing.setContent(content);
        existing.setSearchText(content);
        contentMapper.updateById(existing);
    }

    private void clearRelations(Long experienceId) {
        tagMapper.deleteByExperienceId(experienceId);
        questionMapper.deleteByExperienceId(experienceId);
        supplementMapper.deleteByExperienceId(experienceId);
    }

    private void saveRelations(Long experienceId, ExperienceSaveDTO dto, Long userId) {
        List<Long> tagIds = distinctIds(dto.getTagIds());
        if (!tagIds.isEmpty()) {
            List<Tag> tags = tagService.listByIds(tagIds);
            if (tags.size() != tagIds.size()) {
                throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "标签不存在");
            }
            for (Long tagId : tagIds) {
                ExperienceTag entity = new ExperienceTag();
                entity.setExperienceId(experienceId);
                entity.setTagId(tagId);
                tagMapper.insert(entity);
            }
        }

        int sort = 1;
        List<Long> questionIds = distinctIds(dto.getQuestionIds());
        if (!questionIds.isEmpty()) {
            List<Question> questions = questionService.listByIds(questionIds);
            Map<Long, Question> questionMap = questions.stream()
                    .collect(Collectors.toMap(Question::getId, question -> question));
            if (questionMap.size() != questionIds.size()
                    || questions.stream().anyMatch(question -> !Integer.valueOf(
                    QuestionStatus.PUBLISHED).equals(question.getStatus()))) {
                throw new BizException(ErrorCode.BAD_REQUEST.getCode(),
                        "引用题目不存在或已下架");
            }
            for (Long questionId : questionIds) {
                ExperienceQuestion entity = new ExperienceQuestion();
                entity.setExperienceId(experienceId);
                entity.setQuestionId(questionId);
                entity.setTitleSnapshot(questionMap.get(questionId).getTitle());
                entity.setSort(sort++);
                questionMapper.insert(entity);
            }
        }

        if (dto.getSupplements() != null) {
            for (ExperienceSaveDTO.SupplementDTO supplementDTO : dto.getSupplements()) {
                SupplementQuestion supplement = new SupplementQuestion();
                supplement.setExperienceId(experienceId);
                supplement.setUserId(userId);
                supplement.setTitle(supplementDTO.getTitle().trim());
                supplement.setAnswerMd(supplementDTO.getAnswerMd());
                supplement.setStatus(SupplementStatus.PENDING);
                supplement.setRejectReason("");
                supplementMapper.insert(supplement);

                ExperienceQuestion entity = new ExperienceQuestion();
                entity.setExperienceId(experienceId);
                entity.setSupplementId(supplement.getId());
                entity.setTitleSnapshot(supplement.getTitle());
                entity.setSort(sort++);
                questionMapper.insert(entity);
            }
        }
    }

    private List<ExperienceQuestionVO> questionsOf(Long experienceId) {
        return questionsOf(experienceId, supplementsOf(experienceId).stream()
                .collect(Collectors.toMap(SupplementQuestion::getId, supplement -> supplement)));
    }

    private List<ExperienceQuestionVO> questionsOf(Long experienceId,
                                                   Map<Long, SupplementQuestion> supplementMap) {
        return questionMapper.selectList(new LambdaQueryWrapper<ExperienceQuestion>()
                        .eq(ExperienceQuestion::getExperienceId, experienceId)
                        .orderByAsc(ExperienceQuestion::getSort))
                .stream()
                .map(question -> {
                    ExperienceQuestionVO vo = new ExperienceQuestionVO();
                    vo.setQuestionId(question.getQuestionId());
                    vo.setSupplementId(question.getSupplementId());
                    vo.setTitle(question.getTitleSnapshot());
                    vo.setPending(isSupplementPending(question, supplementMap));
                    return vo;
                })
                .toList();
    }

    private boolean isSupplementPending(ExperienceQuestion question,
                                        Map<Long, SupplementQuestion> supplementMap) {
        if (question.getSupplementId() == null) {
            return false;
        }
        SupplementQuestion supplement = supplementMap.get(question.getSupplementId());
        return supplement == null
                || !Integer.valueOf(SupplementStatus.ACCEPTED).equals(supplement.getStatus());
    }

    private Map<Long, List<TagVO>> tagsOf(List<Long> experienceIds) {
        if (experienceIds.isEmpty()) {
            return Map.of();
        }
        List<ExperienceTag> relations = tagMapper.selectList(
                new LambdaQueryWrapper<ExperienceTag>()
                        .in(ExperienceTag::getExperienceId, experienceIds));
        if (relations.isEmpty()) {
            return Map.of();
        }
        Set<Long> tagIds = relations.stream().map(ExperienceTag::getTagId)
                .collect(Collectors.toSet());
        Map<Long, Tag> tags = tagService.listByIds(tagIds).stream()
                .collect(Collectors.toMap(Tag::getId, tag -> tag));
        Map<Long, List<TagVO>> result = new LinkedHashMap<>();
        for (ExperienceTag relation : relations) {
            Tag tag = tags.get(relation.getTagId());
            if (tag == null) {
                continue;
            }
            TagVO vo = new TagVO();
            vo.setId(tag.getId());
            vo.setName(tag.getName());
            result.computeIfAbsent(relation.getExperienceId(), key -> new ArrayList<>()).add(vo);
        }
        return result;
    }

    private Map<Long, String> contentsOf(Collection<Long> experienceIds) {
        if (experienceIds.isEmpty()) {
            return Map.of();
        }
        return contentMapper.selectList(new LambdaQueryWrapper<ExperienceContent>()
                        .in(ExperienceContent::getExperienceId, experienceIds))
                .stream()
                .collect(Collectors.toMap(ExperienceContent::getExperienceId,
                        ExperienceContent::getContent, (first, second) -> first));
    }

    private Map<Long, Integer> questionCounts(Collection<Long> experienceIds) {
        if (experienceIds.isEmpty()) {
            return Map.of();
        }
        Map<Long, Integer> counts = new HashMap<>();
        questionMapper.selectList(new LambdaQueryWrapper<ExperienceQuestion>()
                        .in(ExperienceQuestion::getExperienceId, experienceIds))
                .forEach(question -> counts.merge(question.getExperienceId(), 1, Integer::sum));
        return counts;
    }

    private Map<Long, AppUser> usersOf(Collection<Long> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        return appUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(AppUser::getId, user -> user));
    }

    private AppUser getUser(Long userId) {
        return appUserService.getById(userId);
    }

    private ExperienceContent contentOf(Long experienceId) {
        return contentMapper.selectOne(new LambdaQueryWrapper<ExperienceContent>()
                .eq(ExperienceContent::getExperienceId, experienceId));
    }

    private List<SupplementQuestion> supplementsOf(Long experienceId) {
        return supplementMapper.selectList(new LambdaQueryWrapper<SupplementQuestion>()
                .eq(SupplementQuestion::getExperienceId, experienceId)
                .orderByAsc(SupplementQuestion::getId));
    }

    private boolean likeExists(Long userId, Long experienceId) {
        return likeMapper.selectCount(new LambdaQueryWrapper<ExperienceLike>()
                .eq(ExperienceLike::getUserId, userId)
                .eq(ExperienceLike::getExperienceId, experienceId)) > 0;
    }

    private Experience requirePublished(Long id) {
        Experience experience = getById(id);
        if (experience == null
                || !Integer.valueOf(ExperienceStatus.PUBLISHED).equals(experience.getStatus())) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "面经不存在或已下架");
        }
        return experience;
    }

    private Experience requireOwn(Long id, Long userId) {
        Experience experience = getById(id);
        if (experience == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "面经不存在");
        }
        if (!userId.equals(experience.getUserId())) {
            throw new BizException(ErrorCode.FORBIDDEN.getCode(), "无权操作他人面经");
        }
        return experience;
    }

    private Experience requireStatus(Long id, int expected, String message) {
        Experience experience = getById(id);
        if (experience == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "面经不存在");
        }
        if (!Integer.valueOf(expected).equals(experience.getStatus())) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), message);
        }
        return experience;
    }

    private void enqueueUpsert(Experience experience) {
        ExperienceContent content = contentOf(experience.getId());
        List<String> tagNames = tagsOf(List.of(experience.getId()))
                .getOrDefault(experience.getId(), List.of())
                .stream()
                .map(TagVO::getName)
                .toList();
        ExperienceDocumentDTO document = ExperienceDocumentConverter.toDocument(experience,
                content == null ? "" : content.getSearchText(), tagNames);
        searchOutboxService.upsertExperience(document);
    }

    private ExperienceLikeVO likeVO(boolean liked, Experience experience) {
        ExperienceLikeVO vo = new ExperienceLikeVO();
        vo.setLiked(liked);
        vo.setLikeCount(nullToZero(experience.getLikeCount()));
        return vo;
    }

    private void checkStatusRange(Integer status) {
        if (status != null && (status < ExperienceStatus.PENDING
                || status > ExperienceStatus.OFFLINE)) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "状态取值 0~3");
        }
    }

    private String auditDetail(Map<String, Object> detail) {
        try {
            return objectMapper.writeValueAsString(detail);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("审计日志序列化失败", exception);
        }
    }

    private List<Long> distinctIds(List<Long> ids) {
        if (ids == null) {
            return List.of();
        }
        return ids.stream().filter(Objects::nonNull).distinct().toList();
    }

    private String excerpt(String content) {
        if (!StringUtils.hasText(content)) {
            return "";
        }
        if (content.length() <= EXCERPT_LENGTH) {
            return content;
        }
        return content.substring(0, EXCERPT_LENGTH) + "…";
    }

    private int nullToZero(Integer value) {
        return value == null ? 0 : value;
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
