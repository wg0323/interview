package com.javainterview.framework.config;

import java.time.Duration;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Elasticsearch 7.12.1 低版本 REST 客户端配置。
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "search.elasticsearch")
public class ElasticsearchProperties {

    private List<String> uris = List.of("http://127.0.0.1:9200");

    private Duration connectTimeout = Duration.ofSeconds(3);

    private Duration socketTimeout = Duration.ofSeconds(10);
}
