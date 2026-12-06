package com.javainterview.wechat.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.wechat.config.WechatProperties;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * 真实微信登录：调用 jscode2session 换取 openid，不记录 secret、code 与 session_key。
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "wechat", name = "mock-enabled", havingValue = "false")
public class RealWechatClient implements WechatClient {

    private static final String ENDPOINT = "https://api.weixin.qq.com/sns/jscode2session";
    private static final String PHONE_ENDPOINT =
            "https://api.weixin.qq.com/wxa/business/getuserphonenumber";
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(3);
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(5);
    private static final int ERRCODE_INVALID_CODE = 40029;
    private static final int ERRCODE_CODE_USED = 40163;

    private final WechatProperties properties;
    private final ObjectMapper objectMapper;
    private final WechatAccessTokenProvider accessTokenProvider;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(CONNECT_TIMEOUT)
            .build();

    @PostConstruct
    public void checkConfig() {
        if (!configured()) {
            log.warn("wechat.appid 或 wechat.secret 未配置，真实微信登录不可用；公开页面仍可访问");
            return;
        }
        log.info("微信登录使用真实 jscode2session，appid={}", properties.getAppid());
    }

    @Override
    public String getOpenid(String code) {
        if (!configured()) {
            throw new BizException(ErrorCode.INTERNAL_ERROR.getCode(), "微信登录未配置");
        }
        URI uri = UriComponentsBuilder.fromUriString(ENDPOINT)
                .queryParam("appid", properties.getAppid())
                .queryParam("secret", properties.getSecret())
                .queryParam("js_code", code)
                .queryParam("grant_type", "authorization_code")
                .build()
                .encode()
                .toUri();
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(READ_TIMEOUT).GET().build();
        try {
            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() != 200) {
                log.error("微信 jscode2session HTTP 状态异常: status={}", response.statusCode());
                throw new BizException(ErrorCode.INTERNAL_ERROR.getCode(), "微信登录服务暂不可用");
            }
            WechatSessionResponse session = objectMapper.readValue(response.body(),
                    WechatSessionResponse.class);
            if (session.getErrcode() != null && session.getErrcode() != 0) {
                log.warn("微信 jscode2session 失败: errcode={}, errmsg={}",
                        session.getErrcode(), session.getErrmsg());
                if (session.getErrcode() == ERRCODE_INVALID_CODE
                        || session.getErrcode() == ERRCODE_CODE_USED) {
                    throw new BizException(ErrorCode.UNAUTHORIZED.getCode(),
                            "登录凭证已失效，请重新进入小程序");
                }
                throw new BizException(ErrorCode.UNAUTHORIZED.getCode(), "微信登录失败，请重试");
            }
            if (!StringUtils.hasText(session.getOpenid())) {
                log.error("微信 jscode2session 返回空 openid");
                throw new BizException(ErrorCode.INTERNAL_ERROR.getCode(), "微信登录服务暂不可用");
            }
            return session.getOpenid();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new BizException(ErrorCode.INTERNAL_ERROR.getCode(), "微信登录服务暂不可用");
        } catch (IOException exception) {
            log.error("调用微信 jscode2session 失败", exception);
            throw new BizException(ErrorCode.INTERNAL_ERROR.getCode(), "微信登录服务暂不可用");
        }
    }

    @Override
    public String getPhoneNumber(String code) {
        if (!configured()) {
            throw new BizException(ErrorCode.INTERNAL_ERROR.getCode(), "微信登录未配置");
        }
        String token;
        try {
            token = accessTokenProvider.getAccessToken();
        } catch (RuntimeException exception) {
            log.error("微信 access_token 不可用，无法获取手机号", exception);
            throw new BizException(ErrorCode.INTERNAL_ERROR.getCode(), "微信服务暂不可用");
        }
        ObjectNode payload = objectMapper.createObjectNode();
        payload.put("code", code);
        HttpRequest request = HttpRequest.newBuilder(
                        URI.create(PHONE_ENDPOINT + "?access_token=" + token))
                .timeout(READ_TIMEOUT)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString(),
                        StandardCharsets.UTF_8))
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            JsonNode body = objectMapper.readTree(response.body());
            int errcode = body.path("errcode").asInt(-1);
            String phone = body.path("phone_info").path("purePhoneNumber").asText("");
            if (errcode != 0 || !StringUtils.hasText(phone)) {
                log.warn("微信手机号解析失败: errcode={}, errmsg={}",
                        errcode, body.path("errmsg").asText());
                throw new BizException(ErrorCode.UNAUTHORIZED.getCode(),
                        "手机号验证已失效，请重新获取");
            }
            return phone;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new BizException(ErrorCode.INTERNAL_ERROR.getCode(), "微信服务暂不可用");
        } catch (IOException exception) {
            log.error("调用微信手机号接口失败", exception);
            throw new BizException(ErrorCode.INTERNAL_ERROR.getCode(), "微信服务暂不可用");
        }
    }

    private boolean configured() {
        return StringUtils.hasText(properties.getAppid())
                && StringUtils.hasText(properties.getSecret());
    }
}
