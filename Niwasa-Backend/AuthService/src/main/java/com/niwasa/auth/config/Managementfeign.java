package com.niwasa.auth.config;


import com.niwasa.auth.dto.managementservicedtos.CreateOrUpdateUserDTO;
import com.niwasa.auth.dto.managementservicedtos.LoginRequestDTO;
import com.niwasa.auth.dto.managementservicedtos.UserDTO;
import jakarta.annotation.security.PermitAll;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "rbac-user-management",
        url = "http://localhost:8090")
public interface Managementfeign {

    @PostMapping("/users")  // ensure this is the RBAC endpoint for creating users
    @PermitAll
    ResponseEntity<UserDTO> createUser(@RequestBody CreateOrUpdateUserDTO createOrUpdateUserDTO);

    @PostMapping("/login")
    @PermitAll
    public ResponseEntity<UserDTO> login(@RequestBody LoginRequestDTO loginRequestDTO);
}
