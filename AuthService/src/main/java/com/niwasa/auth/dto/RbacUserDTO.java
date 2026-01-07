package com.niwasa.auth.dto;

import lombok.Data;
import java.util.List;

@Data
public class RbacUserDTO {
    private Long id;
    private String username;
    private String name;
    private String surname;
    private String gender;
    private boolean enabled;
    private List<String> roles;
    private List<String> permissions;
}


