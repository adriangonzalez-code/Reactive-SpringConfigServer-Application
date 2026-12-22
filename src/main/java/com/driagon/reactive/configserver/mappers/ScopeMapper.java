package com.driagon.reactive.configserver.mappers;

import com.driagon.reactive.configserver.dto.requests.CreateScopeRequest;
import com.driagon.reactive.configserver.dto.requests.UpdateScopeRequest;
import com.driagon.reactive.configserver.dto.responses.CreatedScopeResponse;
import com.driagon.reactive.configserver.dto.responses.GetScopeResponse;
import com.driagon.reactive.configserver.entities.Scope;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;

import java.util.Set;
import java.util.UUID;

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

    /**
     * Maps a Scope entity to a GetScopeResponse DTO when retrieving an existing scope. This mapping includes the scope's ID, name, description, creation timestamp, and update timestamp.
     *
     * @param scope the Scope entity to be mapped
     * @return the corresponding GetScopeResponse DTO
     */
    @Mappings({
            @Mapping(target = "id", source = "id"),
            @Mapping(target = "name", source = "name"),
            @Mapping(target = "description", source = "description")
    })
    GetScopeResponse mapScopeEntityToGetScopeResponse(Scope scope);

    /**
     * Maps an UpdateScopeRequest DTO to an existing Scope entity. This mapping updates the scope's name and description while ignoring the creation timestamp, update timestamp, and version.
     *
     * @param request the UpdateScopeRequest DTO containing the updated details
     * @param scope   the existing Scope entity to be updated
     */
    @Mappings({
            @Mapping(source = "request.name", target = "name"),
            @Mapping(source = "request.description", target = "description"),
            @Mapping(target = "createdAt", ignore = true),
            @Mapping(target = "updatedAt", ignore = true),
            @Mapping(target = "version", ignore = true),
            @Mapping(source = "uuid", target = "id")
    })
    void mapScopeRequestToScope(UpdateScopeRequest request, UUID uuid, @MappingTarget Scope scope);
}
