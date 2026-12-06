package com.javainterview.wechat.client;

/**
 * 微信登录能力，M1 仅实现 mock，接入真实 AppID 后替换为 jscode2session 调用。
 */
public interface WechatClient {

    /**
     * 用 wx.login 的 code 换取 openid。
     */
    String getOpenid(String code);

    /**
     * 用手机号快速验证组件的 code 换取手机号。
     */
    String getPhoneNumber(String code);
}
