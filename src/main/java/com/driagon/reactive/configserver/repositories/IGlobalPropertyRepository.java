package com.driagon.reactive.configserver.repositories;

import com.driagon.reactive.configserver.entities.GlobalProperty;
import org.springframework.data.cassandra.repository.ReactiveCassandraRepository;

import java.util.UUID;

public interface IGlobalPropertyRepository extends ReactiveCassandraRepository<GlobalProperty, UUID> {
}