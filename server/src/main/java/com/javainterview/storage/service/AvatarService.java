package com.javainterview.storage.service;

import com.javainterview.storage.vo.PresignResultVO;
import com.javainterview.user.vo.AppUserVO;

/**
 * 头像上传：预签名与绑定校验。
 */
public interface AvatarService {

    PresignResultVO presignAvatar(Long userId, String contentType);

    AppUserVO bindAvatar(Long userId, String objectKey);
}
