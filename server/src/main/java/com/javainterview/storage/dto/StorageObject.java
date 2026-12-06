package com.javainterview.storage.dto;

/**
 * 对象存储中的文件元数据。
 */
public record StorageObject(long size, String contentType) {
}
