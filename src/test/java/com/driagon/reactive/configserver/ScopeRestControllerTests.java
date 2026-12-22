package com.driagon.reactive.configserver;

import com.driagon.reactive.configserver.entities.Scope;
import com.driagon.reactive.configserver.repositories.IScopeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.mockUser;
import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.springSecurity;

@SpringBootTest
class ScopeRestControllerTests {

    @MockitoBean
    private IScopeRepository repository;

    private WebTestClient client;

    @BeforeEach
    void setUp(@Autowired ApplicationContext context) {
        client = WebTestClient.bindToApplicationContext(context)
                .apply(springSecurity()).build();
    }

    @Test
    void publishesScopeCreationInOpenApi() {
        String operation = "$.paths['/api/v1/scopes'].post";
        client.get().uri("/v3/api-docs").exchange().expectStatus().isOk()
                .expectBody()
                .jsonPath("$.components.securitySchemes.bearerAuth.scheme").isEqualTo("bearer")
                .jsonPath(operation + ".security[0].bearerAuth").exists()
                .jsonPath(operation + ".requestBody.content['application/json'].schema['$ref']")
                .isEqualTo("#/components/schemas/CreateScopeRequest")
                .jsonPath(operation + ".responses['201'].content['application/json'].schema['$ref']")
                .isEqualTo("#/components/schemas/CreatedScopeResponse")
                .jsonPath(operation + ".responses['400']").exists()
                .jsonPath(operation + ".responses['409']").exists();
        var redirect = client.get().uri("/swagger-ui.html").exchange().expectStatus().is3xxRedirection()
                .returnResult(Void.class).getResponseHeaders().getLocation();
        client.get().uri(redirect).exchange().expectStatus().isOk();
        client.get().uri("/v3/api-docs/swagger-config").exchange().expectStatus().isOk();
    }

    @Test
    void createsScopeWithGeneratedIdAndAccessKey() {
        when(repository.findScopeByName("payments")).thenReturn(Mono.empty());
        when(repository.save(any(Scope.class))).thenAnswer(call -> Mono.just(call.getArgument(0, Scope.class)));

        postScope("payments").expectStatus().isCreated().expectBody()
                .jsonPath("$.name").isEqualTo("payments")
                .jsonPath("$.id").isNotEmpty()
                .jsonPath("$.accessSecretKey").isNotEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " "})
    void rejectsBlankName(String name) {
        postScope(name).expectStatus().isBadRequest().expectBody()
                .jsonPath("$.status").isEqualTo("BAD_REQUEST")
                .jsonPath("$.code").isEqualTo(400)
                .jsonPath("$.message").isEqualTo("Error de validación")
                .jsonPath("$.path").isEqualTo("/api/v1/scopes")
                .jsonPath("$.details[0].field").isEqualTo("name")
                .jsonPath("$.details[0].message").isNotEmpty()
                .jsonPath("$.details[0].code").isEqualTo("INVALID_FIELD")
                .jsonPath("$.trace").doesNotExist()
                .jsonPath("$.errors").doesNotExist();
        verifyNoInteractions(repository);
    }

    @Test
    void rejectsMalformedJson() {
        client.mutateWith(mockUser()).post().uri("/api/v1/scopes")
                .contentType(MediaType.APPLICATION_JSON).bodyValue("{").exchange()
                .expectStatus().isBadRequest().expectBody()
                .jsonPath("$.status").isEqualTo("BAD_REQUEST")
                .jsonPath("$.code").isEqualTo(400)
                .jsonPath("$.path").isEqualTo("/api/v1/scopes")
                .jsonPath("$.trace").doesNotExist();
        verifyNoInteractions(repository);
    }

    @Test
    void rejectsDuplicateName() {
        when(repository.findScopeByName("payments")).thenReturn(Mono.just(new Scope()));

        postScope("payments").expectStatus().isEqualTo(409).expectBody()
                .jsonPath("$.status").isEqualTo("CONFLICT")
                .jsonPath("$.code").isEqualTo(409)
                .jsonPath("$.message").isEqualTo("Scope with name payments already exists")
                .jsonPath("$.path").isEqualTo("/api/v1/scopes");
    }

    private WebTestClient.ResponseSpec postScope(String name) {
        return client.mutateWith(mockUser()).post().uri("/api/v1/scopes")
                .contentType(MediaType.APPLICATION_JSON).bodyValue(Map.of("name", name)).exchange();
    }
}
