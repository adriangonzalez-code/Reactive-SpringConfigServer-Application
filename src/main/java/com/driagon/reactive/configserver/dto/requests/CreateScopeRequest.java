package com.driagon.reactive.configserver.dto.requests;

import jakarta.validation.constraints.NotBlank;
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
public class CreateScopeRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = -1197906914690850895L;

    @NotBlank
    private String name;

    private String description;
}