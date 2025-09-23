package com.niwasa.auth.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;

@Service
@Getter
@Setter
public class OktaSecretsInitService {

    private final String clientId;
    private final String clientSecret;
    private final String jwtSecret;
    private final String apiToken;

    public OktaSecretsInitService(
            @Value("${aws.secretsmanager.okta-secret-id}")String oktaId,
            @Value("${aws.secretsmanager.region}") String awsRegion
    ) {
        try{

            ObjectMapper mapper = new ObjectMapper();
            String secretJson = getSecretFromAWS(oktaId, awsRegion);
            JsonNode jsonNode = mapper.readTree(secretJson);

            this.clientId = jsonNode.get("client-id").asText();
            this.clientSecret = jsonNode.get("client-id").asText();
            this.apiToken = jsonNode.get("okta-api-token").asText();
            this.jwtSecret = jsonNode.get("jwt-secret").asText();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    private String getSecretFromAWS(String secretId, String region) {
        try (SecretsManagerClient client = SecretsManagerClient.builder()
                .region(Region.of(region))
                .build()) {

            GetSecretValueResponse response = client.getSecretValue(
                    GetSecretValueRequest.builder()
                            .secretId(secretId)
                            .build()
            );
            return response.secretString();
        }
    }
}

