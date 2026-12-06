package com.javainterview.report.constant;

/**
 * 举报类型；6 为违法违规，提交即隐藏目标。
 */
public final class ReportReasonType {

    public static final int AD = 1;
    public static final int ABUSE = 2;
    public static final int PRIVACY = 3;
    public static final int FALSE = 4;
    public static final int OTHER = 5;
    public static final int ILLEGAL = 6;
    public static final int MIN = AD;
    public static final int MAX = ILLEGAL;

    private ReportReasonType() {
    }
}
