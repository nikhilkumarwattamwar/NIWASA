package com.niwasa.propertylisting.awsdb;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;

import javax.sql.DataSource;

@Configuration
@ConditionalOnProperty(name = "aws.secretsmanager.enabled", havingValue = "true")
@Profile("!local") // Explicitly exclude local profile
public class AwsSecretsDataSourceConfig {

    private static final Logger log = LoggerFactory.getLogger(AwsSecretsDataSourceConfig.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${aws.secretsmanager.db-secret-id}")
    private String secretId;

    @Value("${aws.secretsmanager.region}")
    private String region;

    @Value("${spring.datasource.url}")
    private String jdbcUrl;

    @Bean
    public DataSource dataSource() {
        log.info("Creating DataSource bean using AWS Secrets Manager...");
        log.info("Secret ID: {}", secretId);
        log.info("Region: {}", region);

        if (secretId == null || region == null || jdbcUrl == null) {
            throw new IllegalStateException("AWS secretId, region, or JDBC URL not configured.");
        }

        try {
            String secretJson = getSecretFromAWS(secretId, region);
            log.info("Successfully retrieved secret from AWS Secrets Manager");

            JsonNode jsonNode = objectMapper.readTree(secretJson);

            String username = jsonNode.get("db-username").asText();
            String password = jsonNode.get("db-password").asText();

            HikariDataSource dataSource = new HikariDataSource();
            dataSource.setJdbcUrl(jdbcUrl);
            dataSource.setUsername(username);
            dataSource.setPassword(password);

            log.info("DataSource bean created successfully using AWS secrets");
            return dataSource;

        } catch (Exception e) {
            log.error("Failed to fetch DB secrets from AWS Secrets Manager", e);
            throw new RuntimeException("Failed to create DataSource with AWS secrets", e);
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
}



