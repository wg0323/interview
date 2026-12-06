package com.javainterview.wechat.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.javainterview.common.constant.RedisKeyConstant;
import com.javainterview.wechat.config.WechatProperties;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 微信接口 access_token 缓存：真实模式下按 appid 缓存 7000 秒，避免频繁换取。
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "wechat", name = "mock-enabled", havingValue = "false")
public class WechatAccessTokenProvider {

    private static final String ENDPOINT = "https://api.weixin.qq.com/cgi-bin/token";
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(3);
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(5);
    private static final long CACHE_SECONDS = 7000;

    private final WechatProperties properties;
    private final ObjectMapper objectMapper;
    private final RedissonClient redissonClient;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(CONNECT_TIMEOUT)
            .build();

    /**
     * 获取有效 access_token，未配置 AppID/Secret 时直接失败，不降级。
     */
    public String getAccessToken() {
        if (!StringUtils.hasText(properties.getAppid())
                || !StringUtils.hasText(properties.getSecret())) {
            throw new IllegalStateException("wechat.appid 或 wechat.secret 未配置");
        }
        RBucket<String> bucket = redissonClient.getBucket(
                RedisKeyConstant.WECHAT_ACCESS_TOKEN + properties.getAppid(),
                StringCodec.INSTANCE);
        String cached = bucket.get();
        if (StringUtils.hasText(cached)) {
            return cached;
        }
        synchronized (this) {
            cached = bucket.get();
            if (StringUtils.hasText(cached)) {
                return cached;
            }
            String token = requestToken();
            bucket.set(token, CACHE_SECONDS, TimeUnit.SECONDS);
            return token;
        }
    }

    private String requestToken() {
        URI uri = URI.create(ENDPOINT + "?grant_type=client_credential&appid="
                + properties.getAppid() + "&secret=" + properties.getSecret());
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(READ_TIMEOUT).GET().build();
        try {
            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            JsonNode body = objectMapper.readTree(response.body());
            String token = body.path("access_token").asText("");
            if (!StringUtils.hasText(token)) {
                log.error("微信 access_token 获取失败: errcode={}, errmsg={}",
                        body.path("errcode").asInt(), body.path("errmsg").asText());
                throw new IllegalStateException("微信 access_token 获取失败");
            }
            return token;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("微信 access_token 获取被中断", exception);
        } catch (IOException exception) {
            log.error("调用微信 access_token 接口失败", exception);
            throw new IllegalStateException("微信 access_token 获取失败", exception);
        }
    }
}
