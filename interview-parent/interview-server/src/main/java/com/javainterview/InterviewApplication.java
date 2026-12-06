package com.javainterview;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@MapperScan({
        "com.javainterview.admin.mapper",
        "com.javainterview.audit.mapper",
        "com.javainterview.category.mapper",
        "com.javainterview.comment.mapper",
        "com.javainterview.content.mapper",
        "com.javainterview.experience.mapper",
        "com.javainterview.notification.mapper",
        "com.javainterview.paper.mapper",
        "com.javainterview.question.mapper",
        "com.javainterview.report.mapper",
        "com.javainterview.search.mapper",
        "com.javainterview.user.mapper"
})
public class InterviewApplication {

    public static void main(String[] args) {
        SpringApplication.run(InterviewApplication.class, args);
    }
}
