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

    /**
     * 读取可用账号，不存在或已注销返回 404，已封禁返回 403。
     */
    AppUser getActive(Long userId);

    /**
     * 绑定或换绑手机号，号码已属其他账号时返回 409。
     */
    AppUser bindPhone(Long userId, String phone);

    /**
     * 修改昵称，机审未通过时拒绝。
     */
    AppUser updateNickname(Long userId, String nickname);

    /**
     * 发布类动作前置校验：必须绑定手机号，禁言期内拒绝；封禁由 getActive 拦截。
     */
    void ensureCanPublish(Long userId);

    /**
     * 注销账号：资料与手机号匿名化，内容保留展示为「已注销用户」。
     */
    void deactivate(Long userId);

    /**
     * 管理端处罚：warn / mute7 / mute30 / muteForever / ban / unban。
     */
    void punish(Long userId, String type);
}
