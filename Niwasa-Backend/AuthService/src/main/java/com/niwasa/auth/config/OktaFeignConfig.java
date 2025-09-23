package com.niwasa.auth.config;

import com.niwasa.auth.service.OktaSecretsInitService;
import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OktaFeignConfig {

    @Bean
    public RequestInterceptor requestInterceptor(OktaSecretsInitService oktaSecretsInitService) {
        return template -> {
            template.header("Authorization", "SSWS " + oktaSecretsInitService.getApiToken());
            template.header("Content-Type", "application/json");
        };
    }
}
