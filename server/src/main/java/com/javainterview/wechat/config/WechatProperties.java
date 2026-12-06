package com.javainterview.wechat.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 微信开放能力配置；未配置 AppID 时使用 mock 客户端。
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "wechat")
public class WechatProperties {

    private boolean mockEnabled = true;

    private String appid = "";

    private String secret = "";
}
