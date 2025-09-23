package com.niwasa.auth.dto;

import lombok.*;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OktaUserRequest {
    private Map<String, Object> profile;
    private Map<String, Object> credentials;
}
