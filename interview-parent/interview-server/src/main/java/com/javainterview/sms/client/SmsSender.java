package com.javainterview.sms.client;

/**
 * 短信发送能力；M3 只提供 mock 实现，接入服务商时新增实现类，业务代码不改。
 */
public interface SmsSender {

    /**
     * 发送验证码短信。
     */
    void send(String phone, String code);
}
