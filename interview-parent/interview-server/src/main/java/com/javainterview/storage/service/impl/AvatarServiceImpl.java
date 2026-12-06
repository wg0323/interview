package com.javainterview.storage.service.impl;

import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.storage.dto.StorageObject;
import com.javainterview.storage.service.AvatarService;
import com.javainterview.storage.service.StorageService;
import com.javainterview.storage.util.StorageKeyUtils;
import com.javainterview.storage.vo.PresignResultVO;
import com.javainterview.user.converter.AppUserConverter;
import com.javainterview.user.entity.AppUser;
import com.javainterview.user.service.AppUserService;
import com.javainterview.user.vo.AppUserVO;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 头像上传业务：对象 key 归属校验、大小与类型复核。
 */
@Service
@RequiredArgsConstructor
public class AvatarServiceImpl implements AvatarService {

    private static final long MAX_AVATAR_SIZE = 2L * 1024 * 1024;
    private static final Duration PRESIGN_EXPIRY = Duration.ofMinutes(10);

    private final StorageService storageService;
    private final AppUserService appUserService;

    @Override
    public PresignResultVO presignAvatar(Long userId, String contentType) {
        String objectKey = "avatar/" + userId + "/" + StorageKeyUtils.uuid()
                + "." + StorageKeyUtils.extensionOf(contentType);
        return storageService.presignPut(objectKey, contentType, PRESIGN_EXPIRY);
    }

    @Override
    public AppUserVO bindAvatar(Long userId, String objectKey) {
        String prefix = "avatar/" + userId + "/";
        if (!StringUtils.hasText(objectKey)
                || !objectKey.startsWith(prefix)
                || objectKey.contains("..")) {
            throw new BizException(ErrorCode.FORBIDDEN.getCode(), "无权绑定该头像");
        }
        StorageObject object = storageService.stat(objectKey);
        if (object.size() > MAX_AVATAR_SIZE) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "头像不能超过 2MB");
        }
        if (object.contentType() == null || !object.contentType().startsWith("image/")) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "头像必须是图片");
        }
        AppUser user = appUserService.updateAvatar(userId, storageService.publicUrl(objectKey));
        return AppUserConverter.toVO(user);
    }
}
