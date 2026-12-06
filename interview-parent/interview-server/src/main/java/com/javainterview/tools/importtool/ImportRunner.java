package com.javainterview.tools.importtool;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * import Profile 入口：执行完导入后退出进程。
 */
@Slf4j
@Component
@Profile("import")
@RequiredArgsConstructor
public class ImportRunner implements ApplicationRunner {

    private final BankImporter bankImporter;
    private final ConfigurableApplicationContext context;

    @Override
    public void run(ApplicationArguments args) {
        int resultCode = 0;
        try {
            BankImporter.ImportSummary summary = bankImporter.run();
            log.info("汇总: 总数={} 成功={} 失败={} 重复组={}", summary.total(),
                    summary.success(), summary.failed(), summary.duplicateGroups());
        } catch (Exception exception) {
            log.error("导入失败", exception);
            resultCode = 1;
        }
        final int exitCode = resultCode;
        System.exit(SpringApplication.exit(context, () -> exitCode));
    }
}
