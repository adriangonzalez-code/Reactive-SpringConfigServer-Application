package com.driagon.reactive.configserver.dto.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class CreatedScopeResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = -1750296532321873001L;

    private String id;
    private String name;
    private String description;
    private String accessSecretKey;
    private String createdAt;
    private String updatedAt;
}