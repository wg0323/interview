package com.javainterview.user.constant;

/**
 * 用户状态：0-正常，1-禁言，2-封禁。
 */
public final class UserStatus {

    public static final int NORMAL = 0;
    public static final int MUTED = 1;
    public static final int BANNED = 2;

    private UserStatus() {
    }
}
