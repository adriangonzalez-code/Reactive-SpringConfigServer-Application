package com.driagon.reactive.configserver.controllers;

import com.driagon.reactive.configserver.dto.requests.CreateScopeRequest;
import com.driagon.reactive.configserver.dto.requests.UpdateScopeRequest;
import com.driagon.reactive.configserver.dto.responses.CreatedScopeResponse;
import com.driagon.reactive.configserver.dto.responses.GetScopeResponse;
import com.driagon.reactive.configserver.services.IScopeService;
import com.driagon.reactive.errorhandler.models.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.hibernate.validator.constraints.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/v1/scopes")
@Tag(name = "Scopes", description = "Manage configuration scopes")
@RequiredArgsConstructor
@Validated
public class ScopeRestController {

    private final IScopeService scopeService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create a configuration scope",
            security = @SecurityRequirement(name = "bearerAuth"),
            description = "Creates a scope with a unique name and returns its generated access secret key.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "The name must not be blank. The description is optional.",
                    content = @Content(schema = @Schema(implementation = CreateScopeRequest.class),
                            examples = @ExampleObject(value = """
                                    {"name": "payments", "description": "Payment service configuration"}
                                    """))),
            responses = {
                    @ApiResponse(responseCode = "201", description = "Scope created",
                            content = @Content(schema = @Schema(implementation = CreatedScopeResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid request body or blank scope name",
                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "401", description = "Authentication required", content = @Content),
                    @ApiResponse(responseCode = "403", description = "Requires the USER or ADMIN role",
                            content = @Content),
                    @ApiResponse(responseCode = "409", description = "A scope with this name already exists",
                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public Mono<CreatedScopeResponse> createScope(@RequestBody @Valid CreateScopeRequest request) {
        return this.scopeService.createScope(request);
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<GetScopeResponse>> getScope(@PathVariable @UUID String id) {
        return this.scopeService.getScope(java.util.UUID.fromString(id))
                .map(ResponseEntity::ok);
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<List<GetScopeResponse>>> getScopes() {
        return this.scopeService.getScopes()
                .collectList()
                .map(ResponseEntity::ok);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<GetScopeResponse>> updateScope(@PathVariable @UUID String id, @RequestBody @Valid UpdateScopeRequest request) {

        return this.scopeService.updateScope(java.util.UUID.fromString(id), request)
                .map(ResponseEntity::ok);
    }
}