package com.niwasa.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterUserAccountDTO  {

//    private String username;
//    private String password;
//
//    private String name;
//    private String surname;
//    private String email;
//    private String gender;

    private String username;
    private String password;
    private String name;
    private String surname;
    private String gender;
    private LocalDate birthDate;
    private boolean enabled;
    private String note;
}


