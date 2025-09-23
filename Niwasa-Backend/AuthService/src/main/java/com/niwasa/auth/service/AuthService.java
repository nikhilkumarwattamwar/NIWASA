package com.niwasa.auth.service;


import com.niwasa.auth.client.OktaClient;
import com.niwasa.auth.config.Managementfeign;
import com.niwasa.auth.dto.*;
import com.niwasa.auth.dto.managementservicedtos.CreateOrUpdateUserDTO;
import com.niwasa.auth.dto.managementservicedtos.LoginRequestDTO;
import com.niwasa.auth.dto.managementservicedtos.UserDTO;
import com.niwasa.auth.entity.User;
import com.niwasa.auth.repository.UserRepository;
import com.niwasa.auth.util.JwtUtil;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {

    private Managementfeign managementfeign;

    private final OktaService oktaService;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final OktaClient oktaClient;
    private final RefreshTokenService refreshTokenService;

    public String signup(SignupRequest request) {
        String oktaUserId = oktaService.registerUser(request);
        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .oktaId(oktaUserId)
                .build();
        userRepository.save(user);

        CreateOrUpdateUserDTO rbacDto = CreateOrUpdateUserDTO.builder()
                .username(request.getEmail())
                .password(request.getPassword())
                .name(request.getFullName())
                .surname("N/A")
                .email(request.getEmail())
                .phone(request.getPhone() != null ? request.getPhone() : "N/A")
                .skype(request.getSkype())
                .facebook(request.getFacebook())
                .linkedin(request.getLinkedin())
                .website(request.getWebsite())
                .contactNote(request.getContactNote())
                .address(request.getAddress())
                .address2(request.getAddress2())
                .city(request.getCity())
                .country(request.getCountry())
                .zipCode(request.getZipCode())
                .gender(request.getGender() != null
                        ? (request.getGender() == 1 ? "MALE" : "FEMALE")
                        : "MALE")
                .enabled(true)
                .secured(false)
                .note(request.getNote())
                .build();

        String rbacUserId = null;
        try {
            ResponseEntity<UserDTO> response = managementfeign.createUser(rbacDto);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                rbacUserId = String.valueOf(response.getBody().getId());
            } else {
                log.error("RBAC service returned non-success: {}", response.getStatusCode());
                throw new IllegalStateException("Failed to create user in RBAC service");
            }
        } catch (FeignException e) {
            log.error("RBAC service call failed: {}", e.getMessage(), e);
            throw new RuntimeException("Unable to create user in RBAC service", e);
        }

        return "User registered successfully with Okta ID: " + oktaUserId
                + " and RBAC ID: " + (rbacUserId != null ? rbacUserId : "N/A");
    }

    public LoginResponse login(LoginRequest request) {
        log.info("Login started for user: {}", request.getEmail());

        OktaRequest oktaRequest = new OktaRequest(request.getEmail(), request.getPassword());
        OktaResponse authnResponse = oktaClient.authenticateUser(oktaRequest);

        if (!"SUCCESS".equalsIgnoreCase(authnResponse.getStatus())) {
            throw new BadCredentialsException("Invalid credentials from Okta");
        }

        LoginRequestDTO rbacLoginRequest = new LoginRequestDTO(request.getEmail(), request.getPassword());
        ResponseEntity<UserDTO> rbacResponse = managementfeign.login(rbacLoginRequest);

        if (!rbacResponse.getStatusCode().is2xxSuccessful() || rbacResponse.getBody() == null) {
            throw new BadCredentialsException("Invalid credentials from RBAC service");
        }

        UserDTO rbacUser = rbacResponse.getBody();

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User not found in local DB"));

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
        String refreshToken = refreshTokenService.generateRefreshToken(user.getEmail());

        return new LoginResponse(token, refreshToken, user.getRole().name());
    }

    public Optional<String> refreshToken(String refreshToken) {
        return refreshTokenService.validateRefreshToken(refreshToken)
                .map(email -> {
                    User user = userRepository.findByEmail(email)
                            .orElseThrow(() -> new UsernameNotFoundException("User not found"));
                    return jwtUtil.generateToken(user.getEmail(), user.getRole().name());
                });
    }

    public void logout(String refreshToken) {
        refreshTokenService.deleteRefreshToken(refreshToken);
    }
}
