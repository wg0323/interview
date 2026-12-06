package com.javainterview.wechat.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 微信 jscode2session 响应。
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class WechatSessionResponse {

    private String openid;

    private String unionid;

    @JsonProperty("session_key")
    private String sessionKey;

    private Integer errcode;

    private String errmsg;
}
