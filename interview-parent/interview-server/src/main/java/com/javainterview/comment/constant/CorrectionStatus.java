package com.javainterview.comment.constant;

/**
 * 纠错状态：0-待处理，1-已修正，2-不采纳。
 */
public final class CorrectionStatus {

    public static final int PENDING = 0;
    public static final int FIXED = 1;
    public static final int REJECTED = 2;

    private CorrectionStatus() {
    }
}
