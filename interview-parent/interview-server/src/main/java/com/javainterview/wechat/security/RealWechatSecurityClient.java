package com.javainterview.wechat.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.javainterview.wechat.client.WechatAccessTokenProvider;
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

/**
 * 真实文本机审：调用微信 msgSecCheck，非 pass 或接口异常一律返回 false（按待审处理，不降级放行）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "wechat", name = "mock-enabled", havingValue = "false")
public class RealWechatSecurityClient implements WechatSecurityClient {

    private static final String ENDPOINT = "https://api.weixin.qq.com/wxa/msg_sec_check";
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(3);
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(5);
    private static final int SCENE_PROFILE = 2;

    private final WechatAccessTokenProvider accessTokenProvider;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(CONNECT_TIMEOUT)
            .build();

    @Override
    public boolean checkText(String openid, String content) {
        String token;
        try {
            token = accessTokenProvider.getAccessToken();
        } catch (RuntimeException exception) {
            log.warn("微信 access_token 不可用，内容按待审处理: {}", exception.getMessage());
            return false;
        }
        ObjectNode payload = objectMapper.createObjectNode();
        payload.put("content", content);
        payload.put("version", 2);
        payload.put("scene", SCENE_PROFILE);
        payload.put("openid", openid);
        HttpRequest request = HttpRequest.newBuilder(URI.create(ENDPOINT + "?access_token=" + token))
                .timeout(READ_TIMEOUT)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString(), StandardCharsets.UTF_8))
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            JsonNode body = objectMapper.readTree(response.body());
            int errcode = body.path("errcode").asInt(-1);
            String suggest = body.path("result").path("suggest").asText("");
            if (errcode != 0) {
                log.warn("微信文本机审返回异常: errcode={}, errmsg={}",
                        errcode, body.path("errmsg").asText());
                return false;
            }
            if (!"pass".equals(suggest)) {
                log.info("微信文本机审命中: suggest={}, label={}",
                        suggest, body.path("result").path("label").asInt());
                return false;
            }
            return true;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return false;
        } catch (IOException exception) {
            log.warn("调用微信文本机审失败，内容按待审处理", exception);
            return false;
        }
    }
}
