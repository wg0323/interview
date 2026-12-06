package com.javainterview.comment.converter;

import com.javainterview.comment.entity.Comment;
import com.javainterview.comment.vo.AdminCommentItemVO;
import com.javainterview.comment.vo.CommentVO;
import com.javainterview.comment.vo.MyCommentItemVO;
import com.javainterview.user.entity.AppUser;
import com.javainterview.user.constant.UserStatus;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 评论对象转换：作者已注销时展示「已注销用户」。
 */
public final class CommentConverter {

    private static final String DELETED_AUTHOR = "已注销用户";
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private CommentConverter() {
    }

    public static CommentVO toVO(Comment comment, AppUser author, List<CommentVO> replies) {
        CommentVO vo = new CommentVO();
        vo.setId(comment.getId());
        vo.setTargetType(comment.getTargetType());
        vo.setTargetId(comment.getTargetId());
        vo.setUserId(comment.getUserId());
        vo.setAuthorName(authorName(author));
        vo.setAvatarUrl(authorAvatar(author));
        vo.setContent(comment.getContent());
        vo.setParentId(comment.getParentId());
        vo.setRootId(comment.getRootId());
        vo.setCorrectionType(comment.getCorrectionType());
        vo.setCorrectionStatus(comment.getCorrectionStatus());
        vo.setStatus(comment.getStatus());
        vo.setRisk(Integer.valueOf(1).equals(comment.getIsRisk()));
        vo.setCreateTime(timeText(comment.getCreateTime()));
        vo.setReplies(replies);
        return vo;
    }

    public static MyCommentItemVO toMyItem(Comment comment, String targetTitle,
                                           boolean targetDeleted) {
        MyCommentItemVO vo = new MyCommentItemVO();
        vo.setId(comment.getId());
        vo.setTargetType(comment.getTargetType());
        vo.setTargetId(comment.getTargetId());
        vo.setTargetTitle(targetTitle);
        vo.setTargetDeleted(targetDeleted);
        vo.setContent(comment.getContent());
        vo.setStatus(comment.getStatus());
        vo.setCorrectionType(comment.getCorrectionType());
        vo.setCorrectionStatus(comment.getCorrectionStatus());
        vo.setCreateTime(timeText(comment.getCreateTime()));
        return vo;
    }

    public static AdminCommentItemVO toAdminItem(Comment comment, AppUser author) {
        AdminCommentItemVO vo = new AdminCommentItemVO();
        vo.setId(comment.getId());
        vo.setTargetType(comment.getTargetType());
        vo.setTargetId(comment.getTargetId());
        vo.setUserId(comment.getUserId());
        vo.setAuthorName(authorName(author));
        vo.setContent(comment.getContent());
        vo.setStatus(comment.getStatus());
        vo.setCorrectionType(comment.getCorrectionType());
        vo.setCorrectionStatus(comment.getCorrectionStatus());
        vo.setRisk(Integer.valueOf(1).equals(comment.getIsRisk()));
        vo.setCreateTime(timeText(comment.getCreateTime()));
        return vo;
    }

    public static String authorName(AppUser author) {
        if (author == null || Integer.valueOf(1).equals(author.getIsDeleted())
                || (author.getStatus() != null && author.getStatus() == UserStatus.BANNED)) {
            return DELETED_AUTHOR;
        }
        return author.getNickname() == null || author.getNickname().isEmpty()
                ? DELETED_AUTHOR : author.getNickname();
    }

    public static String authorAvatar(AppUser author) {
        if (author == null || Integer.valueOf(1).equals(author.getIsDeleted())) {
            return "";
        }
        return author.getAvatarUrl() == null ? "" : author.getAvatarUrl();
    }

    public static String timeText(LocalDateTime time) {
        return time == null ? "" : TIME_FORMAT.format(time);
    }
}
