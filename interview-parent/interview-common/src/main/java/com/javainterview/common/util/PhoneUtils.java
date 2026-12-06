package com.javainterview.common.util;

import java.util.regex.Pattern;

/**
 * 中国大陆手机号校验。
 */
public final class PhoneUtils {

    private static final Pattern PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    private PhoneUtils() {
    }

    public static boolean isValid(String phone) {
        return phone != null && PATTERN.matcher(phone).matches();
    }
}
