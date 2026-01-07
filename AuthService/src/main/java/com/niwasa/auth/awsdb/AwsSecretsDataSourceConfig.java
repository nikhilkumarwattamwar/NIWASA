/*
package com.niwasa.auth.awsdb;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

import com.zaxxer.hikari.HikariDataSource;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;

@Configuration
public class AwsSecretsDataSourceConfig {

    private static final Logger log = LoggerFactory.getLogger(AwsSecretsDataSourceConfig.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Bean
    public DataSource dataSource(org.springframework.core.env.Environment environment) {
        log.info("Creating DataSource bean using AWS Secrets Manager...");

        String secretId = environment.getProperty("aws.secretsmanager.db-secret-id");
        String region = environment.getProperty("aws.secretsmanager.region");
        String jdbcUrl = environment.getProperty("spring.datasource.url");

        log.info("Secret ID from config: {}", secretId);
        log.info("Region from config: {}", region);


        if (secretId == null || region == null || jdbcUrl == null) {
            throw new IllegalStateException("AWS secretId, region, or JDBC URL not configured.");
        }

        try {
            String secretJson = getSecretFromAWS(secretId, region);
            log.info("Fetched secret: {}", secretJson);

            JsonNode jsonNode = objectMapper.readTree(secretJson);

            String username = jsonNode.get("db_username").asText();
            String password = jsonNode.get("db_password").asText();

            HikariDataSource dataSource = new HikariDataSource();
            dataSource.setJdbcUrl(jdbcUrl);
            dataSource.setUsername(username);
            dataSource.setPassword(password);

            log.info("DataSource bean created successfully using AWS secrets.");
            return dataSource;

        } catch (Exception e) {
            log.error("Failed to fetch DB secrets from AWS Secrets Manager", e);
            throw new RuntimeException(e);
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
*/
