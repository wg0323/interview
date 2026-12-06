package com.javainterview.sms.service;

/**
 * 短信验证码业务：发送限频、时效校验与错误次数限制。
 */
public interface SmsCodeService {

    /**
     * 发送绑定验证码；同一用户 60 秒内限一次，每日限 5 次。
     */
    void send(Long userId, String phone);

    /**
     * 校验验证码，校验通过后立即失效。
     */
    void verify(Long userId, String phone, String code);
}
