package com.javainterview.content.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.javainterview.content.enums.ContentCheckResult;
import com.javainterview.content.service.SensitiveWordService;
import com.javainterview.wechat.security.WechatSecurityClient;
import org.junit.jupiter.api.Test;

/**
 * 内容安全判定：敏感词优先，机审异常按待审处理。
 */
class ContentSecurityServiceImplTest {

    private static final String OPENID = "mock_openid";

    private final SensitiveWordService sensitiveWordService = mock(SensitiveWordService.class);
    private final WechatSecurityClient wechatSecurityClient = mock(WechatSecurityClient.class);
    private final ContentSecurityServiceImpl service =
            new ContentSecurityServiceImpl(sensitiveWordService, wechatSecurityClient);

    @Test
    void should_return_review_when_sensitive_word_hit() {
        when(sensitiveWordService.contains(anyString())).thenReturn(true);

        assertEquals(ContentCheckResult.REVIEW, service.checkText(OPENID, "含敏感词的内容"));
    }

    @Test
    void should_return_pass_when_sensitive_word_miss_and_wechat_pass() {
        when(sensitiveWordService.contains(anyString())).thenReturn(false);
        when(wechatSecurityClient.checkText(OPENID, "正常内容")).thenReturn(true);

        assertEquals(ContentCheckResult.PASS, service.checkText(OPENID, "正常内容"));
    }

    @Test
    void should_return_review_when_wechat_rejects() {
        when(sensitiveWordService.contains(anyString())).thenReturn(false);
        when(wechatSecurityClient.checkText(OPENID, "可疑内容")).thenReturn(false);

        assertEquals(ContentCheckResult.REVIEW, service.checkText(OPENID, "可疑内容"));
    }

    @Test
    void should_return_review_when_wechat_client_throws() {
        when(sensitiveWordService.contains(anyString())).thenReturn(false);
        when(wechatSecurityClient.checkText(anyString(), anyString()))
                .thenThrow(new IllegalStateException("微信接口不可用"));

        assertEquals(ContentCheckResult.REVIEW, service.checkText(OPENID, "任意内容"));
    }

    @Test
    void should_return_pass_when_text_blank() {
        assertEquals(ContentCheckResult.PASS, service.checkText(OPENID, " "));
    }
}
