package com.driagon.reactive.configserver.dto.responses;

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
public class GetScopeResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = -2961585676947459411L;

    private String id;
    private String name;
    private String description;
}