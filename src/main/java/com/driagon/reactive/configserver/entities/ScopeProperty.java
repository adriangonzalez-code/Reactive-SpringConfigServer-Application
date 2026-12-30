package com.driagon.reactive.configserver.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Version;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Table("properties")
public class ScopeProperty implements Serializable {

    @Serial
    private static final long serialVersionUID = -8641643040014069753L;

    @PrimaryKey
    private UUID id;

    @Column("scope_id")
    private UUID scopeId;

    @Column("key")
    private String key;

    @Column("value")
    private String value;

    @Column("is_secret")
    private boolean secret;

    @Version
    private Long version;

    @CreatedDate
    @Column("created_at")
    private  String createdAt;

    @LastModifiedDate
    @Column("updated_at")
    private String updatedAt;
}