package com.driagon.reactive.configserver.dto.requests;

import jakarta.validation.constraints.NotEmpty;

import java.io.Serial;
import java.io.Serializable;

public record UpdateScopeRequest(
        @NotEmpty String name,
        String description
) implements Serializable {

    @Serial
    private static final long serialVersionUID = 416750426543045441L;
}