package com.niwasa.auth.client;

import com.niwasa.auth.dto.RbacUserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "rbac-service", url = "${RBAC_SERVICE_URL:http://localhost:8082}")
public interface RbacClient {

    @GetMapping("/users/by-email")
    RbacUserDTO getUserByEmail(@RequestParam("email") String email);
}


