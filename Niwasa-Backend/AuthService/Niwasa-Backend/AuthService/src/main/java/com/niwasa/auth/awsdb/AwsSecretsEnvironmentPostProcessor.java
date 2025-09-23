/*
package com.niwasa.auth.awsdb;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.NoArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;

import java.util.HashMap;
import java.util.Map;

@NoArgsConstructor
public class AwsSecretsEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    static {
        System.out.println("AwsSecretsEnvironmentPostProcessor class loaded");
    }
    private static final Logger log = LoggerFactory.getLogger(AwsSecretsEnvironmentPostProcessor.class);

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {

        log.info("class is loading...");

        String secretId = environment.getProperty("aws.secretsmanager.db-secret-id");
        String region = environment.getProperty("aws.secretsmanager.region");

        // If not configured, skip
        if (secretId == null || region == null) {
            return;
        }

        try {
            String secretJson = getSecretFromAWS(secretId, region);
            JsonNode jsonNode = objectMapper.readTree(secretJson);

            Map<String, Object> props = new HashMap<>();

            props.put("spring.datasource.username", jsonNode.get("db_username").asText());
            props.put("spring.datasource.password", jsonNode.get("db_password").asText());

            // Add properties at highest priority so they override YAML
            environment.getPropertySources().addFirst(new MapPropertySource("aws-db-secrets", props));

        } catch (Exception e) {
//            throw new RuntimeException("Failed to fetch DB secrets from AWS Secrets Manager", e);
            log.error("Error inside AwsSecretsEnvironmentPostProcessor", e);
        }
    }

    private String getSecretFromAWS(String secretId, String region) {
        try (SecretsManagerClient client = SecretsManagerClient.builder()
                .region(Region.of(region))
                .build()) {

            GetSecretValueRequest request = GetSecretValueRequest.builder()
                    .secretId(secretId)
                    .build();

            GetSecretValueResponse response = client.getSecretValue(request);
            return response.secretString();
        }
    }

    @Override
    public int getOrder() {
        // Run as early as possible
        return Ordered.HIGHEST_PRECEDENCE;
    }
}

*/
