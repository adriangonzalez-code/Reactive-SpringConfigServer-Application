package com.driagon.reactive.configserver.repositories;

import com.driagon.reactive.configserver.entities.Scope;
import org.springframework.data.cassandra.repository.ReactiveCassandraRepository;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface IScopeRepository extends ReactiveCassandraRepository<Scope, UUID> {

    Mono<Scope> findScopeByName(String name);
}