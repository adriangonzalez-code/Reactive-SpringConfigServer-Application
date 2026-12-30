package com.driagon.reactive.configserver.dto.responses;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

public record PropertyResponse(
        UUID id,
        String key,
        String value,
        Boolean isSecret,
        String createdAt,
        String updatedAt
) implements Serializable {

    @Serial
    private static final long serialVersionUID = 3439766174031842083L;
}