package com.javainterview.content.service.impl;

import com.javainterview.content.enums.ContentCheckResult;
import com.javainterview.content.service.ContentSecurityService;
import com.javainterview.content.service.SensitiveWordService;
import com.javainterview.wechat.security.WechatSecurityClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 先过敏感词，再过微信机审；接口异常按待审处理，不降级放行。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContentSecurityServiceImpl implements ContentSecurityService {

    private final SensitiveWordService sensitiveWordService;
    private final WechatSecurityClient wechatSecurityClient;

    @Override
    public ContentCheckResult checkText(String openid, String text) {
        if (!StringUtils.hasText(text)) {
            return ContentCheckResult.PASS;
        }
        if (sensitiveWordService.contains(text)) {
            log.info("内容命中敏感词，转人工待审");
            return ContentCheckResult.REVIEW;
        }
        try {
            return wechatSecurityClient.checkText(openid, text)
                    ? ContentCheckResult.PASS
                    : ContentCheckResult.REVIEW;
        } catch (RuntimeException exception) {
            log.warn("内容安全检测异常，转人工待审", exception);
            return ContentCheckResult.REVIEW;
        }
    }
}
