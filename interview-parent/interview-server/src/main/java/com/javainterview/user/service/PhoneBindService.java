package com.javainterview.user.service;

import com.javainterview.user.entity.AppUser;

/**
 * 手机号绑定编排：微信组件首次绑定、短信验证换绑。
 */
public interface PhoneBindService {

    /**
     * 用微信手机号快速验证组件的 code 绑定手机号。
     */
    AppUser bindByWechatCode(Long userId, String code);

    /**
     * 向新手机号发送换绑验证码。
     */
    void sendRebindCode(Long userId, String phone);

    /**
     * 校验验证码并换绑手机号。
     */
    AppUser rebind(Long userId, String phone, String code);
}
