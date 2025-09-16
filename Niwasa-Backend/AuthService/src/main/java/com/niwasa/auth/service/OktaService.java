package com.niwasa.auth.service;

import com.niwasa.auth.client.OktaClient;
import com.niwasa.auth.dto.OktaUserRequest;
import com.niwasa.auth.dto.SignupRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class OktaService {

    private final OktaClient oktaClient;

    public String registerUser(SignupRequest request) {
        //user profile object according to okta
        Map<String, Object> profile = Map.of(
                "firstName", request.getFullName().split(" ")[0],
                "lastName", request.getFullName().split(" ").length > 1 ? request.getFullName().split(" ")[1] : "User",
                "email", request.getEmail(),
                "login", request.getEmail()
        );

        Map<String, Object> credentials = Map.of(
                "password", Map.of("value", request.getPassword())
        );

        OktaUserRequest oktaUserRequest = OktaUserRequest.builder()
                .profile(profile)
                .credentials(credentials)
                .build();

        Object response = oktaClient.createUser(oktaUserRequest);

        String oktaUserId = ((Map<String, Object>) response).get("id").toString();

        return oktaUserId;
    }
}
//We want to create the generic AuthService so i created this seperate class. In this class we can provide any user info this will go
//this class to okta.

