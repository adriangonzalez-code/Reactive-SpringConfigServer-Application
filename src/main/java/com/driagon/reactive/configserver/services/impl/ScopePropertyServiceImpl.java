package com.driagon.reactive.configserver.services.impl;

import com.driagon.reactive.configserver.dto.requests.CreatePropertyRequest;
import com.driagon.reactive.configserver.dto.responses.GetScopeResponse;
import com.driagon.reactive.configserver.dto.responses.PropertyResponse;
import com.driagon.reactive.configserver.entities.ScopeProperty;
import com.driagon.reactive.configserver.mappers.ScopePropertyMapper;
import com.driagon.reactive.configserver.repositories.IScopePropertyRepository;
import com.driagon.reactive.configserver.services.IScopePropertyService;
import com.driagon.reactive.configserver.services.IScopeService;
import com.driagon.reactive.errorhandler.exceptions.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ScopePropertyServiceImpl implements IScopePropertyService {

    private final ScopePropertyMapper scopePropertyMapper;

    private final IScopePropertyRepository scopePropertyRepository;

    private final IScopeService scopeService;

    /**
     * Create or update all properties for a given scope.
     *
     * @param scopeId    The scope ID.
     * @param properties The set of properties to set.
     * @return A Mono containing a Set of PropertyResponse objects.
     */
    @Override
    public Mono<Set<PropertyResponse>> setProperties(UUID scopeId, Set<CreatePropertyRequest> properties) {
        /*
         * TODO: Implement reactive logic to create or update properties for a given scopeId.
         *
            * This method should handle the following:
            *       * 1. Validate the input parameters (scopeId and properties).
            *       * 2. Check if the scope exists in the database.
            *       * 3. For each property in the properties set:
            *           * a. Check if the property already exists for the given scope.
            *           * b. If it exists, update the property value.
            *               * 1b. If it is secret, ensure that the value is encrypted before storing it (employ both-side encryption mechanism).
            *           * c. If it does not exist, create a new property entry.
            *               * 1c. If it is secret, ensure that the value is encrypted before storing it (employ both-side encryption mechanism).
            *       * 4. Return a Mono containing a Set of PropertyResponse objects representing the
            *          created or updated properties.
         */

        // Process properties here
        Mono<Boolean> exists = scopeService.existsById(scopeId)
                .switchIfEmpty(Mono.error(new NotFoundException("Scope with ID " + scopeId + " not found.")));

        if (Boolean.TRUE.equals(exists.block())) {
            Set<ScopeProperty> scopeProperties = properties.stream()
                    .filter(property -> property.key() != null && !property.key().isEmpty())
                    .map(property -> scopePropertyMapper.mapCreatePropertyRequestToScopePropertyEntity(property, scopeId))
                    .collect(Collectors.toSet());

            return scopePropertyRepository.saveAll(scopeProperties)
                    .map(savedProperty -> new PropertyResponse(savedProperty.getId(), savedProperty.getKey(), savedProperty.getValue(), savedProperty.isSecret(), savedProperty.getCreatedAt(), savedProperty.getUpdatedAt()))
                    .collect(Collectors.toSet());
        }


        return null;
    }
}