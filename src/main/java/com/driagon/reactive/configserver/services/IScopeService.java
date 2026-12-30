package com.driagon.reactive.configserver.services;

import com.driagon.reactive.configserver.dto.requests.CreateScopeRequest;
import com.driagon.reactive.configserver.dto.requests.UpdateScopeRequest;
import com.driagon.reactive.configserver.dto.responses.CreatedScopeResponse;
import com.driagon.reactive.configserver.dto.responses.GetScopeResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface IScopeService {

    /**
     * Creates a new scope based on the provided request.
     *
     * @param request The request containing the details for the new scope.
     * @return A Mono emitting the response containing the created scope details.
     */
    Mono<CreatedScopeResponse> createScope(CreateScopeRequest request);

    /**
     * Retrieves a scope based on the provided ID.
     *
     * @param id The ID of the scope to retrieve.
     * @return A Mono emitting the response containing the retrieved scope details.
     */
    Mono<GetScopeResponse> getScope(UUID id);

    /**
     * Retrieves all scopes.
     *
     * @return A Flux emitting the responses containing the details of all scopes.
     */
    Flux<GetScopeResponse> getScopes();

    /**
     * Updates an existing scope based on the provided ID and request.
     *
     * @param id      The ID of the scope to update.
     * @param request The request containing the updated details for the scope.
     * @return A Mono emitting the response containing the updated scope details.
     */
    Mono<GetScopeResponse> updateScope(UUID id, UpdateScopeRequest request);

    /**
     * Checks if a scope exists based on the provided ID.
     *
     * @param id The ID of the scope to check.
     * @return A Mono emitting true if the scope exists, false otherwise.
     */
    Mono<Boolean> existsById(UUID id);
}