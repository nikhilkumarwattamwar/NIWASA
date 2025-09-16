/*
package com.niwasa.auth.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
public class DatabaseSecretsInitService {

    @Value("${aws.secretsmanager.db-secret-id}")
    private String dbSecretId;

    @Value("${aws.secretsmanager.region}")
    private String awsRegion;

    @Autowired
    private ConfigurableEnvironment environment;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
    public void init() {
        try {
            String secretJson = getSecretFromAWS(dbSecretId, awsRegion);
            JsonNode jsonNode = objectMapper.readTree(secretJson);

            Map<String, Object> props = new HashMap<>();
            //props.put("spring.datasource.url", jsonNode.get("jdbc-url").asText());
            props.put("spring.datasource.username", jsonNode.get("db_username").asText());
            props.put("spring.datasource.password", jsonNode.get("db_password").asText());

            environment.getPropertySources().addFirst(new MapPropertySource("db-secrets", props));


        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch DB secrets", e);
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
