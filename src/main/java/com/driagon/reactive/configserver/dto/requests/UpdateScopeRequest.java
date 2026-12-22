package com.driagon.reactive.configserver.dto.requests;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class UpdateScopeRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 416750426543045441L;

    @NotEmpty
    private String name;

    private String description;
}