package com.javainterview.user.service.impl;

import com.javainterview.sms.service.SmsCodeService;
import com.javainterview.user.entity.AppUser;
import com.javainterview.user.service.AppUserService;
import com.javainterview.user.service.PhoneBindService;
import com.javainterview.wechat.client.WechatClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 手机号绑定编排实现：首次绑定走微信 code，换绑走短信验证码，落库统一交给 AppUserService。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PhoneBindServiceImpl implements PhoneBindService {

    private final WechatClient wechatClient;
    private final SmsCodeService smsCodeService;
    private final AppUserService appUserService;

    @Override
    public AppUser bindByWechatCode(Long userId, String code) {
        String phone = wechatClient.getPhoneNumber(code);
        return appUserService.bindPhone(userId, phone);
    }

    @Override
    public void sendRebindCode(Long userId, String phone) {
        smsCodeService.send(userId, phone);
    }

    @Override
    public AppUser rebind(Long userId, String phone, String code) {
        smsCodeService.verify(userId, phone, code);
        return appUserService.bindPhone(userId, phone);
    }
}
