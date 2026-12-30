package com.driagon.reactive.configserver.dto.requests;

import java.io.Serial;
import java.io.Serializable;

public record CreatePropertyRequest(
        String key,
        String value,
        Boolean isSecret
) implements Serializable {

    @Serial
    private static final long serialVersionUID = 3439766174031842083L;
}