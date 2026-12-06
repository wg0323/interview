package com.javainterview.wechat.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 微信开放能力配置；mock-enabled=false 时调用真实 jscode2session。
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
