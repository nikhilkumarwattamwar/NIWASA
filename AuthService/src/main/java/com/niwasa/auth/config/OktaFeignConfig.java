package com.niwasa.auth.config;

import com.niwasa.auth.service.OktaSecretsInitService;
import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OktaFeignConfig {

    @Bean
    public RequestInterceptor requestInterceptor(OktaSecretsInitService secrets) {
        return template -> {
            template.header("Authorization", "SSWS " + secrets.getApiToken());
            template.header("Content-Type", "application/json");
        };
    }





/*@Configuration
public class OktaFeignConfig {



    @Bean
    public RequestInterceptor requestInterceptor(OktaSecretsInitService oktaSecretsInitService) {
        return template -> {
            template.header("Authorization", "SSWS " + oktaSecretsInitService.getApiToken()); // SSWS is required for Okta
            template.header("Content-Type", "application/json");
        };
    }*/


    /*@Value("${okta.api.token}")
    private String oktaApiToken;

    @Bean
    public RequestInterceptor requestInterceptor() {
        return template -> {
            template.header("Authorization", "SSWS " + oktaApiToken); // SSWS is required for Okta
            template.header("Content-Type", "application/json");
        };
    }*/
}
