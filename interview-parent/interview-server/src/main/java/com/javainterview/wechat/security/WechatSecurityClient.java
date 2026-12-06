package com.javainterview.wechat.security;

/**
 * 微信内容安全检测；返回 false 表示需要人工复核，调用方按待审处理。
 */
public interface WechatSecurityClient {

    /**
     * 文本机审，openid 为用户在公众号/小程序下的唯一标识。
     */
    boolean checkText(String openid, String content);
}
