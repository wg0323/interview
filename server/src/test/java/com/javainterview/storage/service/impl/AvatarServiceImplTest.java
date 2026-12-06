package com.javainterview.storage.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.javainterview.common.exception.BizException;
import com.javainterview.storage.dto.StorageObject;
import com.javainterview.storage.service.StorageService;
import com.javainterview.user.entity.AppUser;
import com.javainterview.user.service.AppUserService;
import com.javainterview.user.vo.AppUserVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * 头像绑定：归属、大小与正常更新。
 */
@ExtendWith(MockitoExtension.class)
class AvatarServiceImplTest {

    @Mock
    private StorageService storageService;

    @Mock
    private AppUserService appUserService;

    @InjectMocks
    private AvatarServiceImpl avatarService;

    @Test
    void should_reject_when_object_belongs_to_another_user() {
        assertThrows(BizException.class, () -> avatarService.bindAvatar(1L, "avatar/2/a.jpg"));
    }

    @Test
    void should_reject_when_object_too_large() {
        when(storageService.stat("avatar/1/a.jpg"))
                .thenReturn(new StorageObject(3L * 1024 * 1024, "image/jpeg"));

        assertThrows(BizException.class, () -> avatarService.bindAvatar(1L, "avatar/1/a.jpg"));
    }

    @Test
    void should_update_avatar_when_object_valid() {
        when(storageService.stat("avatar/1/a.jpg"))
                .thenReturn(new StorageObject(1024, "image/jpeg"));
        when(storageService.publicUrl("avatar/1/a.jpg"))
                .thenReturn("http://127.0.0.1:9000/interview/avatar/1/a.jpg");
        AppUser user = new AppUser();
        user.setId(1L);
        user.setNickname("用户");
        user.setAvatarUrl("http://127.0.0.1:9000/interview/avatar/1/a.jpg");
        when(appUserService.updateAvatar(1L,
                "http://127.0.0.1:9000/interview/avatar/1/a.jpg")).thenReturn(user);

        AppUserVO vo = avatarService.bindAvatar(1L, "avatar/1/a.jpg");

        assertEquals("http://127.0.0.1:9000/interview/avatar/1/a.jpg", vo.getAvatarUrl());
    }
}
