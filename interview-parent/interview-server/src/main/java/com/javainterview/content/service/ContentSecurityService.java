package com.javainterview.content.service;

import com.javainterview.content.enums.ContentCheckResult;

/**
 * 内容安全：敏感词兜底 + 微信文本机审，命中或无法判定一律转人工待审。
 */
public interface ContentSecurityService {

    /**
     * 检测文本，openid 用于微信机审。
     */
    ContentCheckResult checkText(String openid, String text);
}
