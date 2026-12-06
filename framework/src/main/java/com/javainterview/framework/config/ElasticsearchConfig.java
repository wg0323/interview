package com.javainterview.framework.config;

import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.apache.http.HttpHost;
import org.elasticsearch.client.RestClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Elasticsearch REST Client，低层客户端不依赖 Spring Data ES。
 */
@Configuration
@RequiredArgsConstructor
public class ElasticsearchConfig {

    private final ElasticsearchProperties properties;

    @Bean(destroyMethod = "close")
    public RestClient elasticsearchRestClient() {
        HttpHost[] hosts = properties.getUris().stream()
                .map(ElasticsearchConfig::toHttpHost)
                .toArray(HttpHost[]::new);
        return RestClient.builder(hosts)
                .setRequestConfigCallback(config -> config
                        .setConnectTimeout((int) properties.getConnectTimeout().toMillis())
                        .setSocketTimeout((int) properties.getSocketTimeout().toMillis()))
                .build();
    }

    private static HttpHost toHttpHost(String value) {
        URI uri = URI.create(value);
        return new HttpHost(uri.getHost(), uri.getPort(), uri.getScheme());
    }
}
