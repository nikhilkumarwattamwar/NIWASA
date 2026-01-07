## Niwasa microservices integration (Gateway + AuthService + RBAC + PropertyListing)

This guide wires the four services together so authentication is handled by `AuthService`, while role/permission data is sourced from the RBAC service and enforced at the API Gateway. No existing business logic is changed, and no new YAML or Docker files are added.

### High-level flow
- AuthService authenticates with Okta and issues a JWT.
- Before issuing the JWT, AuthService fetches the user’s roles and permissions from the RBAC service and embeds them in the JWT as claims: `roles` and `permissions`.
- API Gateway validates the JWT and enforces access to downstream routes based on the claims (using RBAC-sourced `roles`/`permissions`). It also forwards user identity and claims to downstream services via headers.
- PropertyListingService continues to operate with existing controllers/business logic; it receives identity/claims via headers.

---

## 1) RBAC service: expose user lookup by email (read-only) and permit it

Expose a read-only endpoint that returns a `UserDTO` (contains both `roles` and `permissions`) by email. Permit only this endpoint to be called without a token, so `AuthService` can populate JWT claims at login.

Edit `microservice-rbac-user-management-master/src/main/java/com/giassi/microservice/demo2/rest/UserRestController.java` and add the following method:

```java
@GetMapping("/by-email")
public UserDTO getUserByEmail(@RequestParam("email") String email) {
    return new UserDTO(userService.getUserByEmail(email));
}
```

Permit just this endpoint in RBAC security. Edit `microservice-rbac-user-management-master/src/main/java/com/giassi/microservice/demo2/configuration/SecurityConfig.java` and add the matcher below (keep existing ones unchanged):

```java
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/actuator/health", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
    .requestMatchers("/users/by-email").permitAll() // allow AuthService to fetch roles/permissions by email
    .requestMatchers("/api/admin/**").hasRole("ADMIN")
    .requestMatchers("/api/host/**").hasAnyRole("HOST", "ADMIN")
    .requestMatchers("/api/guest/**").hasAnyRole("GUEST", "HOST", "ADMIN")
    .anyRequest().authenticated()
)
```

Note: This does not change RBAC business logic; it only exposes an existing service call and permits a single read-only endpoint for integration.

---

## 2) AuthService: fetch roles/permissions from RBAC and embed them into JWT

### 2.1 Create a minimal client DTO for RBAC `UserDTO`
Add a DTO that maps the fields we need from RBAC:

Create file `AuthService/src/main/java/com/niwasa/auth/dto/RbacUserDTO.java`:

```java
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
```

### 2.2 Add a Feign client to call RBAC
Create file `AuthService/src/main/java/com/niwasa/auth/client/RbacClient.java`:

```java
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
```

Note: Uses `RBAC_SERVICE_URL` env var (no YAML needed). Adjust port/host to your RBAC instance.

### 2.3 Extend JWT claims to include `roles` and `permissions`
Edit `AuthService/src/main/java/com/niwasa/auth/util/JwtUtil.java`:

```java
public String generateToken(String email, java.util.List<String> roles, java.util.List<String> permissions) {
    return Jwts.builder()
        .setSubject(email)
        .claim("roles", roles)
        .claim("permissions", permissions)
        .setIssuedAt(new Date())
        .setExpiration(new Date(System.currentTimeMillis() + expirationMs))
        .signWith(getSigningKey(), SignatureAlgorithm.HS256)
        .compact();
}
```

You can keep the existing simple overload if you like, but new code below will use the list-based version to align with RBAC’s claim naming.

### 2.4 Populate claims on login and refresh
Edit `AuthService/src/main/java/com/niwasa/auth/service/AuthService.java`:

1) Inject the new `RbacClient`.

```java
private final RbacClient rbacClient;
```

2) In `login`, after fetching the local `User` and Okta auth, call RBAC and build the JWT with `roles` and `permissions`:

```java
RbacUserDTO rbacUser = rbacClient.getUserByEmail(user.getEmail());
java.util.List<String> roles = rbacUser.getRoles() != null ? rbacUser.getRoles() : java.util.List.of(user.getRole().name());
java.util.List<String> permissions = rbacUser.getPermissions() != null ? rbacUser.getPermissions() : java.util.List.of();

String token = jwtUtil.generateToken(user.getEmail(), roles, permissions);
```

3) In `refreshToken`, rebuild the JWT from RBAC data instead of the local enum only:

```java
return refreshTokenService.validateRefreshToken(refreshToken)
    .map(email -> {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        RbacUserDTO rbacUser = rbacClient.getUserByEmail(user.getEmail());
        java.util.List<String> roles = rbacUser.getRoles() != null ? rbacUser.getRoles() : java.util.List.of(user.getRole().name());
        java.util.List<String> permissions = rbacUser.getPermissions() != null ? rbacUser.getPermissions() : java.util.List.of();
        return jwtUtil.generateToken(user.getEmail(), roles, permissions);
    });
```

These edits preserve existing AuthService business logic (Okta auth, local user data, refresh tokens) while enriching JWT claims from RBAC.

---

## 3) API Gateway: validate JWT, enforce RBAC claims, and forward identity

### 3.1 Fix secret initialization and forward identity/claims
Edit `APIGateway/src/main/java/com/niwasa/apigateway/filter/JwtAuthenticationFilter.java`:

```java
@PostConstruct
public void init() {
    // Expect the same secret used by AuthService; provide via environment (no YAML changes)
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
```

This keeps the gateway stateless while ensuring downstream services receive identity and RBAC claims via headers.

### 3.2 Optional: basic route enforcement using permissions
If you want enforcement at the gateway (without touching downstream services), you can add a small check before `return chain.filter(exchange)` to require permissions based on path/method. For example, for `PropertyListingService`:

```java
String path = exchange.getRequest().getURI().getPath();
String method = exchange.getRequest().getMethodValue();

// Simple convention: map methods to permission keys
String requiredPermission = null;
if (path.startsWith("/api/properties")) {
    if ("GET".equalsIgnoreCase(method)) requiredPermission = "PROPERTY_READ";
    if ("POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method) || "DELETE".equalsIgnoreCase(method) || "PATCH".equalsIgnoreCase(method)) {
        requiredPermission = "PROPERTY_WRITE";
    }
}

if (requiredPermission != null) {
    java.util.Set<String> permissionSet = new java.util.HashSet<>();
    Object permissionsObj = claims.get("permissions");
    if (permissionsObj instanceof java.util.Collection) {
        for (Object p : (java.util.Collection<?>) permissionsObj) permissionSet.add(String.valueOf(p));
    } else if (permissionsObj != null) {
        // stringified array fallback
        permissionSet.add(permissionsObj.toString());
    }
    if (!permissionSet.contains(requiredPermission)) {
        exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
        return exchange.getResponse().setComplete();
    }
}
```

Keep or omit this block based on whether you prefer centralized enforcement at the gateway. Either way, the JWT claims originate from RBAC.

---

## 4) PropertyListingService: no business logic changes required

No code changes are required. The service will receive `X-User-Email`, `X-Roles`, and `X-Permissions` headers from the gateway if needed. Existing endpoints and business logic remain untouched.

If you later decide to self-enforce at service level, you can enable resource server JWT validation and method security, but that is not necessary for this integration.

---

## 5) RBAC data setup (one-time)

Use RBAC endpoints to create permission keys and assign them to roles that should access PropertyListingService:
- Create permissions (if not already present): `PROPERTY_READ`, `PROPERTY_WRITE`.
- Assign `PROPERTY_READ` and `PROPERTY_WRITE` to `HOST` and `ADMIN` roles; assign `PROPERTY_READ` to `GUEST` if view-only is desired.

You can do this via existing RBAC endpoints in `RBACRestController`:
- `POST /users/rbac/permissions` to create permissions
- `POST /users/rbac/roles/{roleId}/permissions/{permissionKey}` to attach permissions to roles

---

## 6) Environment variables (no YAML changes)

Provide these at runtime via environment variables or system properties:
- `RBAC_SERVICE_URL` (for AuthService Feign client), e.g. `http://localhost:8082`
- `jwtsecret` (for API Gateway to validate tokens) — must match the secret used by `AuthService`’s `JwtUtil` signing key

AuthService already derives its signing key from `OktaSecretsInitService`. Ensure the same secret value is exposed to the gateway via `jwtsecret`.

---

## 7) End-to-end test

1) Create roles and permissions in RBAC and assign to users.
2) Sign up/login a user through AuthService. The returned JWT should include `roles` and `permissions` claims.
3) Call PropertyListingService routes through the API Gateway with this JWT in `Authorization: Bearer ...`.
4) The gateway forwards identity/claims to downstream and, if the optional enforcement block is enabled, will return 403 when permissions are missing.

This achieves integration without changing any existing business logic or adding YAML/Docker files. All role/permission data comes from RBAC; AuthService only authenticates and issues tokens enriched with RBAC claims; the Gateway validates and optionally enforces based on those claims.


