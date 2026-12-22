package com.driagon.reactive.configserver.services;

import com.driagon.reactive.configserver.dto.requests.CreateScopeRequest;
import com.driagon.reactive.configserver.dto.responses.CreatedScopeResponse;
import reactor.core.publisher.Mono;

public interface IScopeService {

    /**
     * Creates a new scope based on the provided request.
     *
     * @param request The request containing the details for the new scope.
     * @return A Mono emitting the response containing the created scope details.
     */
    Mono<CreatedScopeResponse> createScope(CreateScopeRequest request);
}