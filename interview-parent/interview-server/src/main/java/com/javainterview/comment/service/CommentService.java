package com.javainterview.comment.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.javainterview.comment.dto.AdminCommentQueryDTO;
import com.javainterview.comment.dto.CommentCreateDTO;
import com.javainterview.comment.dto.CommentQueryDTO;
import com.javainterview.comment.dto.MyCommentQueryDTO;
import com.javainterview.comment.entity.Comment;
import com.javainterview.comment.vo.AdminCommentItemVO;
import com.javainterview.comment.vo.CommentVO;
import com.javainterview.comment.vo.CorrectionGroupVO;
import com.javainterview.comment.vo.MyCommentItemVO;
import com.javainterview.common.response.PageResult;

/**
 * 评论与纠错业务：先发后审、一级回复、纠错状态闭环。
 */
public interface CommentService extends IService<Comment> {

    PageResult<CommentVO> pageApp(CommentQueryDTO query);

    Long create(CommentCreateDTO dto, Long userId);

    void delete(Long id, Long userId);

    PageResult<MyCommentItemVO> pageMine(Long userId, MyCommentQueryDTO query);

    PageResult<AdminCommentItemVO> pageAdmin(AdminCommentQueryDTO query);

    void moderate(Long id, String action, Long adminId, String ip);

    PageResult<CorrectionGroupVO> pageCorrections(Integer pageNo, Integer pageSize);

    void markCorrection(Long id, Integer correctionStatus, Long adminId, String ip);

    /**
     * 举报违规内容自动隐藏评论（一级评论连带回复）。
     */
    void hideByReport(Long id);
}
