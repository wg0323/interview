package com.javainterview.wechat.client;

import com.javainterview.common.util.DigestUtils;
import com.javainterview.wechat.config.WechatProperties;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 本地联调与自动化测试用微信登录桩：按 code 派生稳定的 mock openid，不调用微信接口。
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "wechat", name = "mock-enabled", havingValue = "true",
        matchIfMissing = true)
public class MockWechatClient implements WechatClient {

    private static final String MOCK_PREFIX = "mock_";
    private static final int OPENID_SUFFIX_LENGTH = 24;

    private final WechatProperties properties;

    @PostConstruct
    public void checkConfig() {
        log.warn("微信登录当前使用 mock 实现，openid 由 code 派生；上线前必须接入真实 AppID");
        if (!properties.getAppid().isEmpty()) {
            log.warn("已配置 wechat.appid，但真实微信客户端尚未实现，仍使用 mock");
        }
    }

    @Override
    public String getOpenid(String code) {
        return MOCK_PREFIX + DigestUtils.sha256Hex(code).substring(0, OPENID_SUFFIX_LENGTH);
    }

    @Override
    public String getPhoneNumber(String code) {
        int suffix = (code.hashCode() & 0x7fffffff) % 100_000_000;
        return "138" + String.format("%08d", suffix);
    }
}
