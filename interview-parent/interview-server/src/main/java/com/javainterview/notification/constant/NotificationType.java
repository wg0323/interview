package com.javainterview.notification.constant;

/**
 * 站内消息类型：1-评论回复，2-面经审核，3-纠错状态，4-举报结果。
 */
public final class NotificationType {

    public static final int COMMENT_REPLY = 1;
    public static final int EXPERIENCE_AUDIT = 2;
    public static final int CORRECTION_STATUS = 3;
    public static final int REPORT_RESULT = 4;

    private NotificationType() {
    }
}
