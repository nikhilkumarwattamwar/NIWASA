package com.niwasa.auth.service;


import com.niwasa.auth.client.OktaClient;
import com.niwasa.auth.client.RbacClient;
import com.niwasa.auth.dto.*;
import com.niwasa.auth.entity.User;
import com.niwasa.auth.repository.UserRepository;
import com.niwasa.auth.util.JwtUtil;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final OktaService oktaService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final OktaClient oktaClient;
    private final RefreshTokenService refreshTokenService;
    private final RbacClient rbacClient;

    public String signup(SignupRequest request) {
        System.out.println("Signup started for: " + request.getEmail());
        String oktaUserId = oktaService.registerUser(request);

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .oktaId(oktaUserId)
                .build();

        userRepository.save(user);

        return "User registered successfully with Okta ID: " + oktaUserId;
    }

    public LoginResponse login(LoginRequest request) {
        System.out.println("Login started for: " + request.getEmail());

        // We have to get the user email and password and then authenticate it.
        OktaRequest oktaRequest = new OktaRequest(request.getEmail(), request.getPassword());

        OktaResponse authnResponse = oktaClient.authenticateUser(oktaRequest);

        if (!"SUCCESS".equalsIgnoreCase(authnResponse.getStatus())) {
            throw new BadCredentialsException("Invalid credentials from Okta");
        }


        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User not found in local DB"));


        RbacUserDTO rbacUser = rbacClient.getUserByEmail(user.getEmail());
        java.util.List<String> roles = rbacUser.getRoles() != null ? rbacUser.getRoles() : java.util.List.of(user.getRole().name());
        java.util.List<String> permissions = rbacUser.getPermissions() != null ? rbacUser.getPermissions() : java.util.List.of();

        String token = jwtUtil.generateToken(user.getEmail(), roles, permissions); //creating jwt with RBAC claims
        String refreshToken = refreshTokenService.generateRefreshToken(user.getEmail());

        return new LoginResponse(token,refreshToken, user.getRole().name());
    }

    public Optional<String> refreshToken(String refreshToken) {
        return refreshTokenService.validateRefreshToken(refreshToken)
                .map(email -> {
                    User user = userRepository.findByEmail(email)
                            .orElseThrow(() -> new UsernameNotFoundException("User not found"));
                    RbacUserDTO rbacUser = rbacClient.getUserByEmail(user.getEmail());
                    java.util.List<String> roles = rbacUser.getRoles() != null ? rbacUser.getRoles() : java.util.List.of(user.getRole().name());
                    java.util.List<String> permissions = rbacUser.getPermissions() != null ? rbacUser.getPermissions() : java.util.List.of();
                    return jwtUtil.generateToken(user.getEmail(), roles, permissions);
                });
    }

    public void logout(String refreshToken) {
        refreshTokenService.deleteRefreshToken(refreshToken);
    }

}
