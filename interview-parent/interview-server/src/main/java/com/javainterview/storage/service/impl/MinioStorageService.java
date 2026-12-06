package com.javainterview.storage.service.impl;

import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.common.exception.ServiceUnavailableException;
import com.javainterview.framework.config.MinioProperties;
import com.javainterview.storage.dto.StorageObject;
import com.javainterview.storage.service.StorageService;
import com.javainterview.storage.vo.PresignResultVO;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.RemoveObjectArgs;
import io.minio.StatObjectArgs;
import io.minio.StatObjectResponse;
import io.minio.errors.ErrorResponseException;
import io.minio.http.Method;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * MinIO 预签名与对象元数据。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MinioStorageService implements StorageService {

    private final MinioClient minioClient;
    private final MinioProperties properties;

    @Override
    public PresignResultVO presignPut(String objectKey, String contentType, Duration expiry) {
        try {
            int expiresIn = (int) expiry.getSeconds();
            String uploadUrl = minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.PUT)
                            .bucket(properties.getBucket())
                            .object(objectKey)
                            .expiry(expiresIn)
                            .build());
            PresignResultVO result = new PresignResultVO();
            result.setUploadUrl(uploadUrl);
            result.setObjectKey(objectKey);
            result.setPublicUrl(publicUrl(objectKey));
            result.setExpiresIn(expiresIn);
            return result;
        } catch (Exception exception) {
            throw new ServiceUnavailableException("对象存储暂不可用", exception);
        }
    }

    @Override
    public StorageObject stat(String objectKey) {
        try {
            StatObjectResponse response = minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(properties.getBucket())
                            .object(objectKey)
                            .build());
            return new StorageObject(response.size(), response.contentType());
        } catch (ErrorResponseException exception) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "图片不存在");
        } catch (Exception exception) {
            throw new ServiceUnavailableException("对象存储暂不可用", exception);
        }
    }

    @Override
    public void remove(String objectKey) {
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(properties.getBucket())
                    .object(objectKey)
                    .build());
        } catch (Exception exception) {
            log.warn("删除 MinIO 对象失败: {}", objectKey);
        }
    }

    @Override
    public String publicUrl(String objectKey) {
        String base = properties.getPublicBaseUrl();
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        String key = objectKey.startsWith("/") ? objectKey.substring(1) : objectKey;
        return base + "/" + key;
    }
}
