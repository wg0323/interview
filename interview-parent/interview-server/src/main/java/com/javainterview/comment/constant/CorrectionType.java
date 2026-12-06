package com.javainterview.comment.constant;

/**
 * 纠错类型：1-答案错误，2-内容过时，3-补充，4-其他。
 */
public final class CorrectionType {

    public static final int WRONG = 1;
    public static final int OUTDATED = 2;
    public static final int SUPPLEMENT = 3;
    public static final int OTHER = 4;
    public static final int MIN = WRONG;
    public static final int MAX = OTHER;

    private CorrectionType() {
    }
}
