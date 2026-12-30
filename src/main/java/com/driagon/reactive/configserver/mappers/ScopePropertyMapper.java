package com.driagon.reactive.configserver.mappers;

import com.driagon.reactive.configserver.dto.requests.CreatePropertyRequest;
import com.driagon.reactive.configserver.entities.ScopeProperty;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.Set;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface ScopePropertyMapper {

    @Mappings({
            @Mapping(source = "key", target = "key"),
            @Mapping(source = "value", target = "value"),
            @Mapping(source = "isSecret", target = "secret"),
            @Mapping(source = "scopeId", target = "scopeId"),
            @Mapping(target = "createdAt", ignore = true),
            @Mapping(target = "updatedAt", ignore = true),
            @Mapping(target = "version", ignore = true)
    })
    ScopeProperty mapCreatePropertyRequestToScopePropertyEntity(CreatePropertyRequest property, UUID scopeId);
}