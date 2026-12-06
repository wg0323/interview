package com.javainterview.experience.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.javainterview.common.response.PageResult;
import com.javainterview.experience.dto.AdminExperienceQueryDTO;
import com.javainterview.experience.dto.ExperienceQueryDTO;
import com.javainterview.experience.dto.ExperienceSaveDTO;
import com.javainterview.experience.dto.MyExperienceQueryDTO;
import com.javainterview.experience.entity.Experience;
import com.javainterview.experience.vo.AdminExperienceDetailVO;
import com.javainterview.experience.vo.AdminExperienceListItemVO;
import com.javainterview.experience.vo.ExperienceDetailVO;
import com.javainterview.experience.vo.ExperienceLikeVO;
import com.javainterview.experience.vo.ExperienceListItemVO;
import com.javainterview.experience.vo.MyExperienceItemVO;

/**
 * 面经业务：发布、审核、浏览、点赞与删除。
 */
public interface ExperienceService extends IService<Experience> {

    PageResult<ExperienceListItemVO> pageApp(ExperienceQueryDTO query);

    ExperienceDetailVO getAppDetail(Long id, Long viewerUserId);

    Long create(ExperienceSaveDTO dto, Long userId);

    void update(Long id, ExperienceSaveDTO dto, Long userId);

    void delete(Long id, Long userId);

    ExperienceLikeVO like(Long id, Long userId);

    ExperienceLikeVO unlike(Long id, Long userId);

    PageResult<MyExperienceItemVO> pageMine(Long userId, MyExperienceQueryDTO query);

    PageResult<AdminExperienceListItemVO> pageAdmin(AdminExperienceQueryDTO query);

    AdminExperienceDetailVO getAdminDetail(Long id);

    void approve(Long id, Long adminId, String ip);

    void reject(Long id, String reason, Long adminId, String ip);

    void offline(Long id, Long adminId, String ip);

    /**
     * 评论数增减（发布/删除/审核评论时调用），同步更新 ES 文档。
     */
    void changeCommentCount(Long experienceId, int delta);

    /**
     * 举报违规内容自动下架，不要求管理员身份。
     */
    void hideByReport(Long id);
}
