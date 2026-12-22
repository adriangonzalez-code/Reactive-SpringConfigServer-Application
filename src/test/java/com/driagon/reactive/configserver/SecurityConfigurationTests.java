package com.driagon.reactive.configserver;

import com.driagon.reactive.configserver.entities.Scope;
import com.driagon.reactive.configserver.repositories.IScopeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@SpringBootTest
@Import(SecurityConfigurationTests.DriverEndpoint.class)
class SecurityConfigurationTests {

    private static final String SECRET = UUID.randomUUID().toString();
    private static final String SCOPES = "/api/v1/scopes";
    private static final String DRIVER = "/api/driver/properties";

    @MockitoBean
    private IScopeRepository repository;

    private WebTestClient client;

    @DynamicPropertySource
    static void jwtProperties(DynamicPropertyRegistry registry) {
        registry.add("jwt.secret", () -> SECRET);
    }

    @BeforeEach
    void setUp(@Autowired ApplicationContext context) {
        client = WebTestClient.bindToApplicationContext(context)
                .configureClient().baseUrl("http://localhost:8080").build();
    }

    @Test
    void acceptsSignedUserAndAdminTokensWithoutSessions() {
        when(repository.findScopeByName("payments")).thenReturn(Mono.empty());
        when(repository.save(any(Scope.class))).thenAnswer(call -> Mono.just(call.getArgument(0, Scope.class)));

        for (String role : List.of("USER", "ADMIN")) {
            client.post().uri(SCOPES).headers(headers -> headers.setBearerAuth(token(role)))
                    .contentType(MediaType.APPLICATION_JSON).bodyValue(Map.of("name", "payments"))
                    .exchange().expectStatus().isCreated().expectHeader().doesNotExist(HttpHeaders.SET_COOKIE);
        }
        client.post().uri(SCOPES).exchange().expectStatus().isUnauthorized();
    }

    @Test
    void rejectsExpiredTokensAndTokensSignedWithAnotherKey() {
        String expired = token("ADMIN", SECRET, Instant.now().minusSeconds(300));
        String untrusted = token("ADMIN", UUID.randomUUID().toString(), Instant.now().plusSeconds(300));
        for (String invalid : List.of(expired, untrusted)) {
            client.post().uri(SCOPES).headers(headers -> headers.setBearerAuth(invalid))
                    .exchange().expectStatus().isUnauthorized();
        }
        verifyNoInteractions(repository);
    }

    @Test
    void rejectsInvalidTokensAndInsufficientRoles() {
        client.post().uri(SCOPES).headers(headers -> headers.setBearerAuth("invalid"))
                .exchange().expectStatus().isUnauthorized();
        client.post().uri(SCOPES).headers(headers -> headers.setBearerAuth(token("GUEST")))
                .exchange().expectStatus().isForbidden();
        client.post().uri(DRIVER).headers(headers -> headers.setBearerAuth(token("SCOPE_KEY_AUTH")))
                .exchange().expectStatus().isForbidden();
        client.get().uri("/api/scopes/payments/access-key").headers(headers -> headers.setBearerAuth(token("USER")))
                .exchange().expectStatus().isForbidden();
        client.get().uri("/unlisted").headers(headers -> headers.setBearerAuth(token("ADMIN")))
                .exchange().expectStatus().isForbidden();
        verifyNoInteractions(repository);
    }

    @Test
    void restrictsScopeKeysToDriverRequests() {
        UUID key = UUID.randomUUID();
        Scope scope = Scope.builder().name("payments").accessSecretKey(key).build();
        when(repository.findScopeByName("payments")).thenReturn(Mono.just(scope));
        client.post().uri(DRIVER).header("X-Scope-Name", "payments").header("X-Scope-Access-Key", key.toString())
                .exchange().expectStatus().isOk().expectBody(String.class).isEqualTo("payments");
        client.post().uri(DRIVER).header("X-Scope-Name", "payments").header("X-Scope-Access-Key", "invalid")
                .exchange().expectStatus().isUnauthorized();
        client.post().uri(SCOPES).header("X-Scope-Name", "payments").header("X-Scope-Access-Key", key.toString())
                .exchange().expectStatus().isUnauthorized();
    }

    @Test
    void allowsPreflightForConfiguredOriginsOnly() {
        client.options().uri(SCOPES).header(HttpHeaders.ORIGIN, "http://localhost:4200")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "authorization,content-type")
                .exchange().expectStatus().isOk()
                .expectHeader().valueEquals(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:4200");
        client.options().uri(SCOPES).header(HttpHeaders.ORIGIN, "https://untrusted.example")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                .exchange().expectStatus().isForbidden();
    }

    private static String token(String role) {
        return token(role, SECRET, Instant.now().plusSeconds(300));
    }

    private static String token(String role, String secret, Instant expiresAt) {
        var key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        var claims = JwtClaimsSet.builder().subject("test-user").claim("roles", List.of(role))
                .issuedAt(expiresAt.minusSeconds(600)).expiresAt(expiresAt).build();
        return NimbusJwtEncoder.withSecretKey(key).build()
                .encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    @RestController
    static class DriverEndpoint {
        @PostMapping(DRIVER)
        Mono<String> properties(java.security.Principal principal) {
            return Mono.just(principal.getName());
        }
    }
}
