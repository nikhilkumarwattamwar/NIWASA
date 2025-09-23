package com.niwasa.auth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class RbacSecretsInitService {

    @Value("${rbac.api.token}")
    private String apiToken;

    public String getApiToken() {
        return apiToken;
    }
}

