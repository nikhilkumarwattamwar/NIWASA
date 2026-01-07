/*
package com.niwasa.apigateway.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;

import java.util.HashMap;
import java.util.Map;

@Service
public class GatewayInitService {

    @Value("${aws.secretsmanager.secret-id}")
    private String secretId;

    @Value("${aws.secretsmanager.region}")
    private String awsRegion;

    @Autowired
    private ConfigurableEnvironment environment;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct // Runs automatically at startup
    public void init() {
        try {
            // 1. Fetch secret from AWS
            String secretJson = getSecretFromAWS(secretId, awsRegion);


            JsonNode jsonNode = objectMapper.readTree(secretJson);


            Map<String, Object> props = new HashMap<>();
            props.put("spring.security.oauth2.client.registration.okta.client-id", jsonNode.get("client-id").asText());
            props.put("spring.security.oauth2.client.registration.okta.client-secret", jsonNode.get("client-secret").asText());
            props.put("spring.security.oauth2.client.registration.okta.redirect-uri", jsonNode.get("redirect-uri").asText());
            props.put("spring.security.oauth2.client.provider.okta.issuer-uri", jsonNode.get("issuer-uri").asText());
            props.put("okta.oauth2.audience", jsonNode.get("audience").asText());
            props.put("jwt.secret", jsonNode.get("jwtsecret").asText());

            environment.getPropertySources().addFirst(new MapPropertySource("aws-secrets", props));



        } catch (Exception e) {
            throw new RuntimeException(" Failed to fetch or load secrets from AWS Secrets Manager", e);
        }
    }

    private String getSecretFromAWS(String secretId, String region) {
        SecretsManagerClient client = SecretsManagerClient.builder()
                .region(Region.of(region))
                .build();

        GetSecretValueRequest request = GetSecretValueRequest.builder()
                .secretId(secretId)
                .build();

        GetSecretValueResponse response = client.getSecretValue(request);
        return response.secretString();
    }
}


*/
