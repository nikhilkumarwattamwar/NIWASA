package com.niwasa.auth.dto;

import com.niwasa.auth.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SignupRequest {

    @NotBlank
    private String fullName;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String password;

    private UserRole role;

    // Optional fields for RBAC
    private String surname;
    private String phone;
    private String skype;
    private String facebook;
    private String linkedin;
    private String website;
    private String contactNote;

    private String address;
    private String address2;
    private String city;
    private String country;
    private String zipCode;

    private String note;
    private Boolean secured;
    private Integer gender; // can be 0/1/2 or null
}
