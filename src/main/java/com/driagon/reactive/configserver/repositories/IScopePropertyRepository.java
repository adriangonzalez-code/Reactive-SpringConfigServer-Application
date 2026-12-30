package com.driagon.reactive.configserver.repositories;

import com.driagon.reactive.configserver.entities.ScopeProperty;
import org.springframework.data.cassandra.repository.ReactiveCassandraRepository;

import java.util.UUID;

public interface IScopePropertyRepository extends ReactiveCassandraRepository<ScopeProperty, UUID> {
}