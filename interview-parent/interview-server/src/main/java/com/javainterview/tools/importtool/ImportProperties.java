package com.javainterview.tools.importtool;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 导入工具参数。
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "import")
public class ImportProperties {

    private String rootDir = "../docs/output";
    private String bank = "";
    private boolean dryRun = false;
    private String bucket = "interview";
    private String publicBaseUrl = "http://127.0.0.1:9000/interview";
}
