package com.javainterview.comment.constant;

/**
 * 评论状态：0-待审，1-发布，2-删除。
 */
public final class CommentStatus {

    public static final int PENDING = 0;
    public static final int PUBLISHED = 1;
    public static final int DELETED = 2;

    private CommentStatus() {
    }
}
