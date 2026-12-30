package com.driagon.reactive.configserver.services.impl;

import com.driagon.reactive.configserver.dto.requests.CreateScopeRequest;
import com.driagon.reactive.configserver.dto.requests.UpdateScopeRequest;
import com.driagon.reactive.configserver.dto.responses.CreatedScopeResponse;
import com.driagon.reactive.configserver.dto.responses.GetScopeResponse;
import com.driagon.reactive.configserver.entities.Scope;
import com.driagon.reactive.configserver.mappers.ScopeMapper;
import com.driagon.reactive.configserver.repositories.IScopeRepository;
import com.driagon.reactive.configserver.services.IScopeService;
import com.driagon.reactive.errorhandler.exceptions.BusinessException;
import com.driagon.reactive.errorhandler.exceptions.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ScopeService implements IScopeService {

    private final IScopeRepository scopeRepository;

    private final ScopeMapper scopeMapper;

    @Override
    public Mono<CreatedScopeResponse> createScope(CreateScopeRequest request) {
        return scopeRepository.findScopeByName(request.name())
                .flatMap(existing -> Mono.<CreatedScopeResponse>error(
                        new BusinessException("Scope with name " + request.name() + " already exists")))
                .switchIfEmpty(Mono.defer(() -> {
                    Scope scope = this.scopeMapper.mapCreateScopeRequestToScopeEntity(request);
                    return this.scopeRepository.save(scope).map(this.scopeMapper::mapScopeEntityToCreatedScopeResponse);
                }));
    }

    @Override
    public Mono<GetScopeResponse> getScope(UUID id) {
        return scopeRepository.findById(id)
                .map(scopeMapper::mapScopeEntityToGetScopeResponse)
                .switchIfEmpty(Mono.error(new NotFoundException("Scope with id " + id + " not found")));
    }

    @Override
    public Flux<GetScopeResponse> getScopes() {
        return scopeRepository.findAll()
                .map(scopeMapper::mapScopeEntityToGetScopeResponse);
    }

    @Override
    public Mono<GetScopeResponse> updateScope(UUID id, UpdateScopeRequest request) {
        return scopeRepository.findById(id)
                .switchIfEmpty(Mono.error(new NotFoundException("Scope with id " + id + " not found")))
                .flatMap(existingScope -> {
                    this.scopeMapper.mapScopeRequestToScope(request, id, existingScope);
                    return scopeRepository.save(existingScope);
                })
                .map(scopeMapper::mapScopeEntityToGetScopeResponse);
    }

    /**
     * Checks if a scope exists based on the provided ID.
     *
     * @param id The ID of the scope to check.
     * @return A Mono emitting true if the scope exists, false otherwise.
     */
    @Override
    public Mono<Boolean> existsById(UUID id) {
        return scopeRepository.existsById(id);
    }
}