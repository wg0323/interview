package com.javainterview.auth.security;

import com.example.auth.core.spi.WeChatAuthClient;
import com.javainterview.wechat.client.WechatClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 复用项目既有微信客户端（含 mock 开关与 access_token 缓存），不引入 auth-wechat。
 */
@Component
@RequiredArgsConstructor
public class InterviewWeChatAuthClient implements WeChatAuthClient {

    private final WechatClient wechatClient;

    @Override
    public String getPhoneNumber(String phoneCode, WeChatApp app) {
        return wechatClient.getPhoneNumber(phoneCode);
    }

    @Override
    public String getOpenid(String jsCode, WeChatApp app) {
        return wechatClient.getOpenid(jsCode);
    }
}
