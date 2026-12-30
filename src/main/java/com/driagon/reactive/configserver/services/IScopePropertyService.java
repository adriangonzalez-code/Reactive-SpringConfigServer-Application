package com.driagon.reactive.configserver.services;

import com.driagon.reactive.configserver.dto.requests.CreatePropertyRequest;
import com.driagon.reactive.configserver.dto.responses.PropertyResponse;
import reactor.core.publisher.Mono;

import java.util.Set;
import java.util.UUID;

public interface IScopePropertyService {

    /**
     * Create or update all properties for a given scope.
     *
     * @param scopeId The scope ID.
     * @param properties The set of properties to set.
     * @return A Mono containing a Set of PropertyResponse objects.
     */
    Mono<Set<PropertyResponse>> setProperties(UUID scopeId, Set<CreatePropertyRequest> properties);
}