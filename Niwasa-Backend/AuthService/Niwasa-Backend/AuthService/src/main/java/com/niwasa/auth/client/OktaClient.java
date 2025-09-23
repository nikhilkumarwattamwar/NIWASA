package com.niwasa.auth.client;

import com.niwasa.auth.config.OktaFeignConfig;
import com.niwasa.auth.dto.OktaRequest;
import com.niwasa.auth.dto.OktaResponse;
import com.niwasa.auth.dto.OktaUserRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "oktaClient", url = "${okta.api.base-url}", configuration = OktaFeignConfig.class)
public interface OktaClient {
    @PostMapping(value = "/api/v1/users?activate=true", consumes = MediaType.APPLICATION_JSON_VALUE)
    Object createUser(@RequestBody OktaUserRequest request);

    @PostMapping(value = "/api/v1/authn", consumes = MediaType.APPLICATION_JSON_VALUE)
    OktaResponse authenticateUser(@RequestBody OktaRequest request);
}
