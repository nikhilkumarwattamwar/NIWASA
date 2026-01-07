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

    @Value("${okta.client-id}")
    private String clientId;

    @Value("${okta.client-secret}")
    private String clientSecret;

    @Value("${okta.api-token}")
    private String apiToken;

    @Value("${jwt.secret}")
    private String jwtSecret;

/*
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
*/



}


    /*private String getSecretFromAWS(String secretId, String region) {
        SecretsManagerClient client = SecretsManagerClient.builder()
                .region(Region.of(region))
                .build();

        GetSecretValueRequest request = GetSecretValueRequest.builder()
                .secretId(secretId)
                .build();

        GetSecretValueResponse response = client.getSecretValue(request);
        return response.secretString();
    }*/

 /* @Value("${aws.secretsmanager.okta-secret-id}")
    private String oktaSecretId;

    @Value("${aws.secretsmanager.region}")
    private String awsRegion;

    @Autowired
    private ConfigurableEnvironment environment;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
    public void init() {
        try {
            String secretJson = getSecretFromAWS(oktaSecretId, awsRegion);
            JsonNode jsonNode = objectMapper.readTree(secretJson);

            Map<String, Object> props = new HashMap<>();
            props.put("spring.security.oauth2.client.registration.okta.client-id", jsonNode.get("client-id").asText());
            props.put("spring.security.oauth2.client.registration.okta.client-secret", jsonNode.get("client-secret").asText());
            props.put("spring.security.oauth2.client.registration.okta.redirect-uri", jsonNode.get("redirect-uri").asText());
            props.put("spring.security.oauth2.client.provider.okta.issuer-uri", jsonNode.get("issuer-uri").asText());
            props.put("okta.oauth2.audience", jsonNode.get("audience").asText());
            props.put("jwt.secret", jsonNode.get("jwtsecret").asText());

            environment.getPropertySources().addFirst(new MapPropertySource("okta-secrets", props));
            System.out.println("Okta secrets loaded");

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch Okta secrets", e);
        }
    }*/
