package com.javainterview.user.utils;

import java.security.SecureRandom;

/**
 * 默认随机昵称生成，避免使用姓名首字母。
 */
public final class NicknameUtils {

    private static final String CHARS = "abcdefghijkmnpqrstuvwxyz23456789";
    private static final int SUFFIX_LENGTH = 6;
    private static final String PREFIX = "用户";
    private static final SecureRandom RANDOM = new SecureRandom();

    private NicknameUtils() {
    }

    public static String randomNickname() {
        StringBuilder suffix = new StringBuilder(SUFFIX_LENGTH);
        for (int i = 0; i < SUFFIX_LENGTH; i++) {
            suffix.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
        }
        return PREFIX + suffix;
    }
}
