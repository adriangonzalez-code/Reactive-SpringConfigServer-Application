package com.driagon.reactive.configserver.dto.requests;

import jakarta.validation.constraints.NotBlank;

import java.io.Serial;
import java.io.Serializable;

public record CreateScopeRequest(
        @NotBlank String name,
        String description
) implements Serializable {

    @Serial
    private static final long serialVersionUID = -1197906914690850895L;
}