package com.driagon.reactive.configserver.dto.responses;

import java.io.Serial;
import java.io.Serializable;

public record GetScopeResponse(
        String id,
        String name,
        String description,
        Boolean secret
) implements Serializable {

    @Serial
    private static final long serialVersionUID = -2961585676947459411L;
}