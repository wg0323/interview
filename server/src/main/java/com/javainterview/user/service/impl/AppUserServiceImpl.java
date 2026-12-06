package com.javainterview.user.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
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
