package com.javainterview.user.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.user.constant.UserStatus;
import com.javainterview.user.entity.AppUser;
import com.javainterview.user.mapper.AppUserMapper;
import com.javainterview.user.service.AppUserService;
import com.javainterview.user.utils.NicknameUtils;
import java.time.LocalDateTime;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

/**
 * 小程序用户业务实现。
 */
@Service
public class AppUserServiceImpl extends ServiceImpl<AppUserMapper, AppUser>
        implements AppUserService {

    @Override
    public AppUser findOrCreateByOpenid(String openid) {
        AppUser user = lambdaQuery().eq(AppUser::getOpenid, openid).one();
        if (user == null) {
            user = createUser(openid);
        }
        AppUser loginTime = new AppUser();
        loginTime.setId(user.getId());
        loginTime.setLastLoginTime(LocalDateTime.now());
        updateById(loginTime);
        return user;
    }

    @Override
    public AppUser updateAvatar(Long userId, String avatarUrl) {
        AppUser user = getById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "用户不存在");
        }
        AppUser update = new AppUser();
        update.setId(userId);
        update.setAvatarUrl(avatarUrl);
        updateById(update);
        user.setAvatarUrl(avatarUrl);
        return user;
    }

    private AppUser createUser(String openid) {
        AppUser user = new AppUser();
        user.setOpenid(openid);
        user.setNickname(NicknameUtils.randomNickname());
        user.setAvatarUrl("");
        user.setStatus(UserStatus.NORMAL);
        try {
            save(user);
            return user;
        } catch (DuplicateKeyException exception) {
            AppUser existing = lambdaQuery().eq(AppUser::getOpenid, openid).one();
            if (existing == null) {
                throw exception;
            }
            return existing;
        }
    }
}
