package com.niwasa.auth.service;


import com.niwasa.auth.client.OktaClient;
import com.niwasa.auth.config.Managementfeign;
import com.niwasa.auth.dto.*;
import com.niwasa.auth.dto.managementservicedtos.CreateOrUpdateUserDTO;
import com.niwasa.auth.dto.managementservicedtos.UserDTO;
import com.niwasa.auth.dto.managementservicedtos.LoginRequestDTO;
import com.niwasa.auth.entity.User;
import com.niwasa.auth.repository.UserRepository;
import com.niwasa.auth.util.JwtUtil;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    @Autowired
    private Managementfeign managementfeign;

    private final OktaService oktaService;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final OktaClient oktaClient;
    private final RefreshTokenService refreshTokenService;

    public String signup(SignupRequest request) {
        System.out.println("Signup started for: " + request.getEmail());

        // Step 1: Create user in Okta
        String oktaUserId = oktaService.registerUser(request);

        // Step 2: Save locally in Auth DB
        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .oktaId(oktaUserId)
                //.enabled(true)
                .build();

        userRepository.save(user);

        // Step 3: Map SignupRequest to RBAC CreateOrUpdateUserDTO
        CreateOrUpdateUserDTO rbacDto = CreateOrUpdateUserDTO.builder()
                .username(request.getEmail())
                .password(request.getPassword())
                .name(request.getFullName())
                .surname("N/A")  // optional, if no surname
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

        // Step 4: Call RBAC service via Feign
        String rbacUserId = null;
        try {
            ResponseEntity<UserDTO> response = managementfeign.createUser(rbacDto);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                // Convert Long ID from RBAC to String
                rbacUserId = String.valueOf(response.getBody().getId());
                System.out.println("User successfully registered in RBAC service with ID: " + rbacUserId);

                // Optional: save RBAC ID in local DB if needed
                // user.setRbacId(rbacUserId);
                // userRepository.save(user);
            } else {
                System.err.println("RBAC service returned non-OK status: " + response.getStatusCode());
            }
        } catch (FeignException e) {
            System.out.println("Failed to register user in RBAC service: " + e.getMessage());
            // Optional: handle rollback if needed
        }

        // Step 5: Return both IDs
        return "User registered successfully with Okta ID: " + oktaUserId
                + " and RBAC ID: " + (rbacUserId != null ? rbacUserId : "N/A");
    }




    public LoginResponse login(LoginRequest request) {
        System.out.println("Login started for: " + request.getEmail());

        // Step 1: Authenticate with Okta (if needed for your flow)
        OktaRequest oktaRequest = new OktaRequest(request.getEmail(), request.getPassword());
        OktaResponse authnResponse = oktaClient.authenticateUser(oktaRequest);

        if (!"SUCCESS".equalsIgnoreCase(authnResponse.getStatus())) {
            throw new BadCredentialsException("Invalid credentials from Okta");
        }

        // Step 2: Authenticate with RBAC service
        LoginRequestDTO rbacLoginRequest = new LoginRequestDTO(request.getEmail(), request.getPassword());
        ResponseEntity<UserDTO> rbacResponse = managementfeign.login(rbacLoginRequest);

        if (!rbacResponse.getStatusCode().is2xxSuccessful() || rbacResponse.getBody() == null) {
            throw new BadCredentialsException("Invalid credentials from RBAC service");
        }

        UserDTO rbacUser = rbacResponse.getBody();

        // Step 3: Load user from local DB
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User not found in local DB"));

        // Step 4: Generate JWT & Refresh Token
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
