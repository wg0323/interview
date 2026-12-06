package com.javainterview.storage.util;

import java.util.UUID;

/**
 * 对象 key 生成工具，统一图片扩展名。
 */
public final class StorageKeyUtils {

    private StorageKeyUtils() {
    }

    public static String extensionOf(String contentType) {
        if ("image/png".equals(contentType)) {
            return "png";
        }
        if ("image/webp".equals(contentType)) {
            return "webp";
        }
        return "jpg";
    }

    public static String uuid() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
