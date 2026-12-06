package com.javainterview.user.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.javainterview.user.entity.AppUser;

/**
 * 小程序用户业务。
 */
public interface AppUserService extends IService<AppUser> {

    /**
     * 按 openid 查询用户，不存在则创建默认昵称账号并刷新登录时间。
     */
    AppUser findOrCreateByOpenid(String openid);

    /**
     * 更新头像地址并返回最新用户。
     */
    AppUser updateAvatar(Long userId, String avatarUrl);
}
