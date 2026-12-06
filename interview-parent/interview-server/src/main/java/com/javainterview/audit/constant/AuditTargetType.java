package com.javainterview.audit.constant;

/**
 * 审计日志目标类型，与 audit_log.target_type 注释一致。
 */
public final class AuditTargetType {

    public static final int NONE = 0;
    public static final int QUESTION = 1;
    public static final int EXPERIENCE = 2;
    public static final int COMMENT = 3;
    public static final int USER = 4;
    public static final int REPORT = 5;

    private AuditTargetType() {
    }
}
