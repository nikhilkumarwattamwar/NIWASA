package com.niwasa.apigateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationFilter implements GlobalFilter {

//    @Value("${jwt.secret}") this is giving error because the value we are getting is
    private String secretKey;


    @Autowired
    private Environment environment;

    @PostConstruct
    public void init() {
        this.secretKey = environment.getProperty("jwtsecret");
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        String token = authHeader.substring(7);

        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(secretKey)
                    .parseClaimsJws(token)
                    .getBody();

            String email = claims.getSubject();
            Object rolesObj = claims.get("roles");
            Object permissionsObj = claims.get("permissions");

            String rolesHeader = rolesObj == null ? "" : rolesObj.toString();
            String permissionsHeader = permissionsObj == null ? "" : permissionsObj.toString();

            // Basic gateway-side authorization for PropertyListingService
            String path = exchange.getRequest().getURI().getPath();
            String method = exchange.getRequest().getMethod().name();

            String requiredPermission = null;
            if (path.startsWith("/api/properties")) {
                if ("GET".equalsIgnoreCase(method)) {
                    requiredPermission = "PROPERTY_READ";
                } else if ("POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method)
                        || "DELETE".equalsIgnoreCase(method) || "PATCH".equalsIgnoreCase(method)) {
                    requiredPermission = "PROPERTY_WRITE";
                }
            }

            if (requiredPermission != null) {
                java.util.Set<String> permissionSet = new java.util.HashSet<>();
                if (permissionsObj instanceof java.util.Collection) {
                    for (Object p : (java.util.Collection<?>) permissionsObj) {
                        permissionSet.add(String.valueOf(p));
                    }
                } else if (permissionsObj != null) {
                    permissionSet.add(permissionsObj.toString());
                }
                if (!permissionSet.contains(requiredPermission)) {
                    exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                    return exchange.getResponse().setComplete();
                }
            }

            exchange.getRequest().mutate()
                    .header("X-User-Email", email)
                    .header("X-Roles", rolesHeader)
                    .header("X-Permissions", permissionsHeader)
                    .build();

        } catch (Exception e) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        return chain.filter(exchange);
    }
}
