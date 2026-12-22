package com.driagon.reactive.configserver.mappers;

import com.driagon.reactive.configserver.dto.requests.CreateScopeRequest;
import com.driagon.reactive.configserver.dto.responses.CreatedScopeResponse;
import com.driagon.reactive.configserver.entities.Scope;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.Set;

@Mapper(componentModel = "spring")
public interface ScopeMapper {

    /**
     * Maps a CreateScopeRequest DTO to a Scope entity. This mapping includes the scope's name and description.
     *
     * @param request the CreateScopeRequest DTO to be mapped
     * @return the corresponding Scope entity
     */
    @Mappings({
            @Mapping(target = "id", expression = "java(java.util.UUID.randomUUID())"),
            @Mapping(target = "name", source = "name"),
            @Mapping(target = "description", source = "description"),
            @Mapping(target = "accessSecretKey", expression = "java(java.util.UUID.randomUUID())"),
            @Mapping(target = "createdAt", ignore = true),
            @Mapping(target = "updatedAt", ignore = true),
            @Mapping(target = "version", ignore = true)
    })
    Scope mapCreateScopeRequestToScopeEntity(CreateScopeRequest request);

    /**
     * Maps a Scope entity to a CreatedScopeResponse DTO when a new scope is created. This mapping includes the scope's ID, name, description, access secret key, creation timestamp, and update timestamp.
     *
     * @param scope the Scope entity to be mapped
     * @return the corresponding CreatedScopeResponse DTO
     */
    @Mappings({
            @Mapping(target = "id", source = "id"),
            @Mapping(target = "name", source = "name"),
            @Mapping(target = "description", source = "description"),
            @Mapping(target = "accessSecretKey", source = "accessSecretKey"),
            @Mapping(target = "createdAt", source = "createdAt"),
            @Mapping(target = "updatedAt", source = "updatedAt")
    })
    CreatedScopeResponse mapScopeEntityToCreatedScopeResponse(Scope scope);
}
