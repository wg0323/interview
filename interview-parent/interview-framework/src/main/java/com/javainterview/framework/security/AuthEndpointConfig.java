package com.javainterview.framework.security;

import com.example.auth.core.config.AuthProperties;
import com.example.auth.web.AuthEndpointRegistrar;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

/**
 * 覆盖 starter 的认证端点注册器：项目里有 springdoc/actuator 的 HandlerMapping，
 * 按类型注入会命中多个，这里显式指定 MVC 的 requestMappingHandlerMapping。
 */
@Configuration
@Profile("!import")
public class AuthEndpointConfig {

    @Bean
    public AuthEndpointRegistrar authEndpointRegistrar(
            @Qualifier("requestMappingHandlerMapping") RequestMappingHandlerMapping handlerMapping,
            AuthProperties properties,
            ApplicationContext applicationContext) {
        return new AuthEndpointRegistrar(handlerMapping, properties, applicationContext);
    }
}
