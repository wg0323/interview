package com.javainterview.storage.service;

import com.javainterview.storage.dto.StorageObject;
import com.javainterview.storage.vo.PresignResultVO;
import java.time.Duration;

/**
 * 对象存储能力：预签名上传、元数据查询与公开地址。
 */
public interface StorageService {

    PresignResultVO presignPut(String objectKey, String contentType, Duration expiry);

    StorageObject stat(String objectKey);

    void remove(String objectKey);

    String publicUrl(String objectKey);
}
