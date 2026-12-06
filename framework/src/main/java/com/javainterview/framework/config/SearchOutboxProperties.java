package com.javainterview.framework.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 搜索 Outbox 同步参数。
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "search.outbox")
public class SearchOutboxProperties {

    private boolean enabled = true;

    private int batchSize = 100;

    private long pollIntervalMs = 5000;

    private int maxRetryCount = 8;
}
