package com.javainterview.framework.security.idempotent;

import java.time.Duration;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 幂等键参数，统一配置，不为单个接口开特例。
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "idempotent")
public class IdempotencyProperties {

    private int minKeyLength = 8;

    private int maxKeyLength = 128;

    /** 处理中状态存活时间，必须大于业务最长耗时 */
    private Duration inProgressTtl = Duration.ofSeconds(30);

    /** 完成状态保留时间，即重放窗口 */
    private Duration completedTtl = Duration.ofHours(24);

    /** 可缓存结果上限（字节），超出时不缓存结果；需覆盖最长答案的 JSON 体积 */
    private int maxResultBytes = 256 * 1024;
}
