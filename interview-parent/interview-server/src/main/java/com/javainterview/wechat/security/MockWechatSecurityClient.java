package com.javainterview.wechat.security;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 内容安全桩：本地与测试环境一律放行，生产由真实实现替换。
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "wechat", name = "mock-enabled", havingValue = "true",
        matchIfMissing = true)
public class MockWechatSecurityClient implements WechatSecurityClient {

    @PostConstruct
    public void checkConfig() {
        log.warn("微信内容安全当前使用 mock 实现，文本机审一律放行；上线前必须关闭 mock");
    }

    @Override
    public boolean checkText(String openid, String content) {
        return true;
    }
}
