package com.driagon.reactive.configserver.dto.responses;

import java.io.Serial;
import java.io.Serializable;

public record CreatedScopeResponse(
        String id,
        String name,
        String description,
        String accessSecretKey,
        String createdAt,
        String updatedAt
) implements Serializable {

    @Serial
    private static final long serialVersionUID = -1750296532321873001L;
}