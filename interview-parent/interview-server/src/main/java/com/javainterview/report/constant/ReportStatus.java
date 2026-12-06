package com.javainterview.report.constant;

/**
 * 举报状态：0-待处理，1-已处置，2-驳回。
 */
public final class ReportStatus {

    public static final int PENDING = 0;
    public static final int DISPOSED = 1;
    public static final int REJECTED = 2;

    private ReportStatus() {
    }
}
