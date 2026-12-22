# Reactive Config Server

A database-backed configuration management REST API built with Spring WebFlux and Apache Cassandra.

## Table of contents

- [Overview](#overview)
- [Purpose and learning objectives](#purpose-and-learning-objectives)
- [Project status](#project-status)
- [Technology stack](#technology-stack)
- [Architecture](#architecture)
- [Getting started](#getting-started)
- [Application configuration](#application-configuration)
- [Cassandra data model](#cassandra-data-model)
- [REST API](#rest-api)
- [Validation and business rules](#validation-and-business-rules)
- [Reactive implementation](#reactive-implementation)
- [Security and secrets](#security-and-secrets)
- [Testing](#testing)
- [Troubleshooting](#troubleshooting)
- [Development roadmap](#development-roadmap)
- [References](#references)

## Overview

Reactive Config Server is a custom centralized configuration service. It allows applications to manage configuration properties grouped into scopes. Instead of relying on version-controlled `.properties` or `.yaml` files in a Git repository, configuration values are stored in Apache Cassandra and managed through a REST API.

A **scope** represents a logical configuration boundary, such as an application or microservice. Each scope can contain multiple named properties. Properties can contain ordinary configuration values or sensitive values that require encryption.

This project is a reactive reimplementation of an existing configuration management application built with Java, Spring MVC, Spring Data JPA, Spring Security and PostgreSQL. It is an independent REST service; it does not require Spring Cloud Config Server or claim compatibility with the Spring Cloud Config client protocol.

## Purpose and learning objectives

The project is intended to provide hands-on experience with reactive programming while reusing a familiar business domain.

- Learn Spring WebFlux and Project Reactor using a real application rather than isolated examples.
- Implement non-blocking database operations using Spring Data Reactive Cassandra.
- Understand the differences between relational and query-driven database modeling.
- Learn Cassandra keyspaces, partition keys, clustering columns, CQL and secondary indexes.
- Practice reactive composition with `Mono`, `Flux`, `map`, `flatMap`, `concatMap` and error-handling operators.
- Preserve familiar Controller–Service–Repository separation, request validation and response DTOs.
- Explore auditing, optimistic locking, reactive security, secret encryption and automated testing.

## Project status

This README documents the target architecture and the local development setup. The initial scope creation flow has been implemented and exercised successfully against Cassandra. The remaining endpoints and capabilities below represent the intended application design until their implementation is verified.

| Capability | Status |
| --- | --- |
| Reactive application connected to Cassandra | Initial implementation working |
| Create a scope | Initial implementation working |
| Lookup a scope by name and prevent duplicate submissions | In progress |
| Scope auditing and optimistic locking | Planned / being integrated |
| Retrieve scopes and scope details | Planned |
| Create and update properties in one operation | Planned |
| Retrieve and remove properties | Planned |
| Encrypt sensitive property values | Planned |
| Scope access keys and reactive authorization | Planned |
| Unit, integration and reactive API tests | Planned |

API paths, sample DTOs and configuration defaults in this README are the proposed contract. Refer to the actual controller mappings, DTOs and Maven configuration for the current implementation.

## Technology stack

| Technology | Role |
| --- | --- |
| Java | Application language (Java 21 is the original target; check the configured Maven Java version) |
| Spring Boot | Dependency management, application configuration and runtime |
| Spring WebFlux | Non-blocking HTTP endpoints |
| Project Reactor | Reactive publishers and composition |
| Spring Data Reactive Cassandra | Reactive persistence and repositories |
| Apache Cassandra 5.x | Distributed wide-column database; the local example uses the 5.0 image |
| Jakarta Validation / Hibernate Validator | Request validation |
| Spring Security | Reactive authentication and authorization (target) |
| Maven | Dependency management, build and tests |
| Docker | Local Cassandra runtime |
| Lombok / MapStruct | Optional support for reducing boilerplate and mapping entities to DTOs |
| JUnit 5, Mockito, Reactor Test, WebTestClient | Planned test tooling |
| Testcontainers | Recommended for Cassandra integration tests |

The original synchronous implementation uses Spring Boot 3.5. The reactive project's observed runtime includes Spring Data Cassandra 5.2.1 and Reactor Core 3.9.1. Use the Spring Boot parent/BOM and Java version declared in the project's `pom.xml` as the authoritative version configuration rather than manually mixing incompatible dependency versions.

### Maven dependency overview

The application uses the Spring Boot-managed starters for its chosen Boot release. The following dependency names illustrate the intended setup:

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webflux</artifactId>
    </dependency>

    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-cassandra-reactive</artifactId>
    </dependency>

    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>

    <!-- Add when implementing reactive authentication/authorization. -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>

    <!-- Test dependencies; select the test starters for the Boot release in use. -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>io.projectreactor</groupId>
        <artifactId>reactor-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

Do not add the MVC or JPA starters merely to obtain REST or database support. WebFlux and the reactive Cassandra starter provide the intended HTTP and persistence stacks.

## Architecture

The application follows a layered architecture with non-blocking I/O from the REST controller through the repository.

```mermaid
flowchart LR
    C[REST client] --> W[WebFlux controller]
    W --> V[Jakarta Validation]
    V --> S[Reactive service]
    S --> R[Reactive Cassandra repository]
    R --> DB[(Apache Cassandra)]
    S -. secret processing .-> E[Encryption provider]
```

| Layer | Responsibility |
| --- | --- |
| Controller | Receive requests, validate DTOs and compose HTTP responses |
| Service | Business rules, scope ownership, create/update decisions and secret processing |
| Repository | Reactive database reads, writes and deletes |
| Mapper | Convert between request DTOs, entities and response DTOs |
| Exception handler | Translate domain errors into appropriate HTTP responses |
| Security | Authenticate clients and enforce scope-level access controls |

### Proposed source structure

The base package is based on the application's observed controller package. Adapt the structure to the actual repository.

```text
src/
├── main/
│   ├── java/com/driagon/reactive/configserver/
│   │   ├── config/
│   │   ├── controllers/
│   │   ├── services/
│   │   ├── repositories/
│   │   ├── entities/
│   │   ├── dto/
│   │   ├── mappers/
│   │   ├── exceptions/
│   │   └── security/
│   └── resources/
│       ├── application.yml
│       └── application-local.yml
└── test/
    └── java/com/driagon/reactive/configserver/
```

## Getting started

### 1. Prerequisites

Install or make available:

- JDK 21 or the Java version required by the project.
- Git and Maven (or use the Maven Wrapper if included).
- Docker Engine or Docker Desktop.
- An IDE such as IntelliJ IDEA.
- Optional: DataGrip or another Cassandra-compatible GUI; curl or an HTTP client.

For Windows development with WSL, enable Docker Desktop integration for the WSL distribution containing the project, or use an existing Docker Engine configuration.

Verify the tools:

```bash
java -version
mvn -version
docker version
git --version
```

### 2. Obtain the source code

Clone the project from its actual repository, or open the existing local checkout in IntelliJ IDEA.

```bash
git clone <repository-url>
cd <repository-directory>
```

Replace the placeholders with your repository URL and folder name; this README does not assume a published repository URL.

### 3. Run Cassandra with Docker

Run the official Cassandra image and use a named volume to preserve its data.

```bash
docker run -d \
  --name config-server-cassandra \
  -p 127.0.0.1:9042:9042 \
  -v config-server-cassandra-data:/var/lib/cassandra \
  -e CASSANDRA_CLUSTER_NAME=ConfigCluster \
  cassandra:5.0
```

| Parameter | Purpose |
| --- | --- |
| `--name` | Assign a stable name to the container |
| `-p 127.0.0.1:9042:9042` | Expose the Cassandra native transport port locally only |
| `-v` | Keep database data in a persistent Docker volume |
| `CASSANDRA_CLUSTER_NAME` | Set the cluster name |
| `cassandra:5.0` | Select the Cassandra 5.0 image series |

This is an isolated local-learning setup. It does not enable database authentication or transport encryption and must not be exposed as a production database. Pin an approved patch version or image digest in reproducible environments.

Cassandra may take some time to initialize. Inspect its status and logs:

```bash
docker ps --filter name=config-server-cassandra
docker logs --tail 100 config-server-cassandra
docker exec config-server-cassandra nodetool status
```

A running container is not necessarily a ready database. Confirm that CQL connections work:

```bash
docker exec config-server-cassandra cqlsh -e "SELECT data_center FROM system.local;"
```

If the command fails during initialization, wait and retry. The default local datacenter is expected to be `datacenter1`; use the actual reported value if it differs.

#### Alternative: Docker Compose

Instead of the `docker run` command above, create a local `compose.yaml` with the following example:

```yaml
services:
  cassandra:
    image: cassandra:5.0
    container_name: config-server-cassandra
    ports:
      - "127.0.0.1:9042:9042"
    environment:
      CASSANDRA_CLUSTER_NAME: ConfigCluster
    volumes:
      - cassandra-data:/var/lib/cassandra
    healthcheck:
      test: ["CMD", "cqlsh", "-e", "SELECT data_center FROM system.local;"]
      interval: 15s
      timeout: 10s
      retries: 12
      start_period: 60s

volumes:
  cassandra-data:
```

```bash
docker compose up -d
docker compose ps
```

Choose one setup method to avoid a container-name or port conflict. Compose uses its own project-scoped volume unless explicitly configured to reuse an existing volume.

### 4. Create the Cassandra keyspace

Open Cassandra's CQL shell:

```bash
docker exec -it config-server-cassandra cqlsh
```

Run:

```sql
CREATE KEYSPACE IF NOT EXISTS config_server
WITH replication = {
    'class': 'NetworkTopologyStrategy',
    'datacenter1': 1
}
AND durable_writes = true;

USE config_server;

DESCRIBE KEYSPACES;
```

The replication factor of one is suitable only for a single-node local environment. Use the actual datacenter name. Production replication settings must be designed for the deployed cluster.

The keyspace is required before an application configured to use it can connect. Unlike the PostgreSQL Docker image, the official Cassandra image does not create this application keyspace through PostgreSQL-style database/user/password environment variables.

### 5. Configure the application

Use the configuration described in the next section. For first-time local use, enable `create-if-not-exists` in the local profile to generate missing tables from mapped entities.

### 6. Build and run

If the repository includes the Maven Wrapper:

```bash
./mvnw clean verify
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

Otherwise, use the installed Maven executable:

```bash
mvn clean verify
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

On Windows outside WSL, use `mvnw.cmd` if included.

You can also run the main Spring Boot application from IntelliJ IDEA with the `local` profile active and Java SDK configured.

The default HTTP port in these examples is 8080. In a terminal, run the sample scope creation request in the [REST API](#rest-api) section, adjusting its path, body and authentication to your current controller implementation.

### 7. Verify persisted data

Open the CQL shell or connect through the IDE:

```sql
USE config_server;
DESCRIBE TABLES;
DESCRIBE TABLE scopes;

SELECT * FROM scopes LIMIT 20;
```

The limited query is intended for a small local development table. Avoid unbounded production scans.

In IntelliJ IDEA Ultimate or DataGrip, create an Apache Cassandra data source using host `localhost`, port `9042`, keyspace `config_server` and the connection settings for your local cluster. Download the driver if prompted.

### 8. Stop and restart Cassandra

```bash
docker stop config-server-cassandra
docker start config-server-cassandra
```

The named volume retains data between restarts. Wait for the database to be ready before running the application again.

For a Compose-managed container, use `docker compose stop` and `docker compose up -d`. Do not remove volumes unless you intentionally want to delete all stored data.

## Application configuration

### application.yml

Use environment variables for settings that may differ between environments.

```yaml
spring:
  application:
    name: reactive-config-server
  cassandra:
    contact-points: ${CASSANDRA_CONTACT_POINTS:localhost:9042}
    local-datacenter: ${CASSANDRA_LOCAL_DATACENTER:datacenter1}
    keyspace-name: ${CASSANDRA_KEYSPACE:config_server}
    schema-action: none

server:
  port: ${SERVER_PORT:8080}
```

### application-local.yml

```yaml
spring:
  cassandra:
    schema-action: create-if-not-exists
```

| Variable | Default | Description |
| --- | --- | --- |
| `CASSANDRA_CONTACT_POINTS` | `localhost:9042` | Cassandra contact point(s) |
| `CASSANDRA_LOCAL_DATACENTER` | `datacenter1` | Driver's local datacenter |
| `CASSANDRA_KEYSPACE` | `config_server` | Application keyspace |
| `SERVER_PORT` | `8080` | HTTP server port |
| `SPRING_PROFILES_ACTIVE` | — | Set to `local` for the local configuration |

Spring Boot also supports its standard environment-variable mapping, such as `SPRING_CASSANDRA_KEYSPACE_NAME`. Choose a consistent convention in your deployment configuration.

If authentication is enabled on Cassandra, provide the configured credentials through secret-backed environment variables or a secure configuration provider. For example, in a profile used only with an authenticated cluster:

```yaml
spring:
  cassandra:
    username: ${CASSANDRA_USERNAME}
    password: ${CASSANDRA_PASSWORD}
```

These properties do not enable authentication on Cassandra itself. Configure the Cassandra authenticator and users separately. Use TLS and a restricted service role in secured environments.

### Schema management

Spring Data Cassandra supports startup schema actions similar to, but not equivalent to, Hibernate schema generation.

| Action | Behavior |
| --- | --- |
| `none` | No automatic schema changes |
| `create` | Creates mapped tables; existing tables may cause startup errors |
| `create-if-not-exists` | Creates missing mapped tables, types and indexes |
| `recreate` | Drops and recreates mapped tables; destroys their data |
| `recreate-drop-unused` | Drops tables in the keyspace, including unused ones; destructive |

There is no direct equivalent of Hibernate's `ddl-auto=update`. Adding a mapped field does not alter an existing table automatically.

Use `create-if-not-exists` for development and versioned, reviewed CQL migrations for production. Do not use destructive schema actions against data you intend to preserve.

## Cassandra data model

Cassandra modeling starts with access patterns rather than normalized relationships.

### Access patterns

| Required query | Proposed access path |
| --- | --- |
| Scope by ID | Primary key on `scopes.id` |
| Scope by name | Case-insensitive storage-attached index (SAI) |
| All scopes | Bounded/paged scope listing; revisit design if scale requires it |
| All properties for a scope | Partition key `scope_id` |
| Property by scope and property ID | Full composite primary key |

### Reference CQL schema

The following represents the proposed schema, including auditing and optimistic locking. Use it as a design reference or as the basis for a reviewed migration. For manual schema initialization, set `schema-action: none` and keep the CQL consistent with the actual entity mappings.

```sql
USE config_server;

CREATE TABLE IF NOT EXISTS scopes (
    id uuid PRIMARY KEY,
    name text,
    created_at timestamp,
    updated_at timestamp,
    version bigint
);

CREATE TABLE IF NOT EXISTS properties_by_scope (
    scope_id uuid,
    property_id uuid,
    property_name text,
    property_value text,
    secret boolean,
    created_at timestamp,
    updated_at timestamp,
    version bigint,
    PRIMARY KEY (scope_id, property_id)
);

CREATE INDEX IF NOT EXISTS scopes_name_idx
ON scopes (name)
USING 'sai'
WITH OPTIONS = {'case_sensitive': 'false'};
```

The property partition key is `scope_id` and its clustering key is `property_id`. This groups related properties while allowing their names to be corrected without changing identity. Cassandra does not enforce foreign keys or uniqueness on non-primary-key fields.

Use distinct, intentionally bounded partitions and plan operational limits for how many properties a scope can contain. Additional scope or property attributes should be introduced using explicit schema migrations.

### Scope name matching

To keep original capitalization but perform case-insensitive matching, use a Cassandra 5.x SAI index.

```java
@SaiIndexed(value = "scopes_name_idx", caseSensitive = false)
private String name;
```

The repository may declare:

```java
Mono<Boolean> existsByName(String name);
```

The index allows a name predicate without explicitly requesting filtering, but does not provide a uniqueness constraint. Checking existence before inserting is sufficient for basic validation, not for strict concurrent uniqueness.

If strict uniqueness is required, define a canonical name policy (such as trimming and lowercasing using `Locale.ROOT`) and consider a name reservation table keyed by the canonical name with conditional writes. Design recovery for failures between writes to the reservation table and the scope table.

If an index already exists with different options, explicitly migrate it. Changing the Java index annotation or using `IF NOT EXISTS` does not modify its existing options.

### Auditing

Spring Data's auditing infrastructure can populate creation and modification times automatically.

```java
@Configuration
@EnableReactiveCassandraAuditing
public class CassandraConfig {
}
```

```java
@CreatedDate
@Column("created_at")
private Instant createdAt;

@LastModifiedDate
@Column("updated_at")
private Instant updatedAt;

@Version
private Long version;
```

Use imports from `org.springframework.data.annotation` for the three auditing/version annotations and `org.springframework.data.cassandra.config` for reactive auditing configuration.

Cassandra identifiers are assigned by the application. A nullable version field lets Spring Data identify new UUID-backed entities and enables optimistic locking through lightweight transactions. Preserve the existing creation timestamp and version during updates. `Persistable` is another option for entity state detection when optimistic locking is not required.

If you introduce new fields in an existing database, add any missing columns using migrations and initialize existing versions consistently before enabling versioned updates. Optimistic locking has an additional database cost and detects changes to the loaded row, not every possible stale client edit. Auditing is application-side and is not a replacement for a database migration or audit history.

## REST API

The following table defines the proposed API surface. Only the initial scope-creation flow is confirmed; align the routes, fields and status codes with the actual controllers before using this README as an API contract.

Base URL: `http://localhost:8080/api/v1`

| Method | Proposed endpoint | Description |
| --- | --- | --- |
| POST | `/scopes` | Create a scope |
| GET | `/scopes` | List scopes |
| GET | `/scopes/{scopeId}` | Retrieve a scope by ID |
| GET | `/scopes/{scopeId}/properties` | List properties without exposing secrets to the management UI |
| PUT | `/scopes/{scopeId}/properties` | Save a collection of new and existing properties |
| DELETE | `/scopes/{scopeId}/properties/{propertyId}` | Remove a property |
| POST | `/scopes/{scopeId}/access-keys` | Issue a scope access key, subject to authorization (planned) |

The final client-facing configuration delivery endpoint, access-key rotation and authentication scheme are to be defined. A management list endpoint should not return decrypted secrets by default.

### Example: Create scope

```bash
curl -i -X POST http://localhost:8080/api/v1/scopes \
  -H 'Content-Type: application/json' \
  -d '{"name":"SessionAPI"}'
```

If Spring Security is active, use the authentication mechanism configured in your application. The unauthenticated example is only for an explicitly permitted local endpoint. Adjust the example if your request DTO requires additional fields.

Example response (illustrative):

```json
{
  "id": "c52b6358-2ffa-4643-bd19-606e56b833a4",
  "name": "SessionAPI"
}
```

### Example: Save properties

A single save operation accepts several requests. A null property ID means create; a non-null ID means update an existing property within the specified scope.

```json
[
  {
    "id": null,
    "name": "cache.enabled",
    "value": "true",
    "secret": false
  },
  {
    "id": "49c34612-c6ad-4e35-a8ee-87fe03502045",
    "name": "cache.timeout",
    "value": "300",
    "secret": false
  },
  {
    "id": "e172e4d0-0860-4229-917a-85520a75c32f",
    "name": "database.password",
    "value": null,
    "secret": true
  }
]
```

The final item represents an unchanged, previously stored secret. The frontend should send null for an unchanged secret, not a masked placeholder or encrypted value. Use newly entered plaintext only when deliberately changing the secret; transmit it over an authenticated, encrypted connection. The management response contains the generated or existing property ID and returns null for secret values.

The save operation is a bulk merge: missing properties are not deleted. A separate removal endpoint performs deletion. With server-generated IDs for new items, retries can create extra rows; if using PUT, introduce an idempotency strategy to satisfy its expected semantics, or use POST for a non-idempotent bulk-save action.

## Validation and business rules

### Request validation

Spring Boot Starter Validation integrates with WebFlux controllers. Keep field-level constraints in request DTOs and database-dependent business rules in services.

```java
public record PropertyRequest(
    UUID id,
    @NotBlank @Size(max = 255) String name,
    @Size(max = 4096) String value,
    @NotNull Boolean secret
) {

    @JsonIgnore
    @AssertTrue(message = "Property value is required")
    public boolean isValueValid() {
        return value != null
            ? !value.isBlank()
            : id != null && Boolean.TRUE.equals(secret);
    }
}
```

The size limits are illustrative. This example rejects blank values; if blank configuration values are legitimate, adjust the rule. `Boolean` detects an omitted secret flag, while a primitive boolean would default to false. An existing secret may have a null value in the request, but only the service can verify its persisted secret state.

At the controller boundary, validate collections and their elements:

```java
@RequestBody @NotEmpty
List<@NotNull @Valid PropertyRequest> requests
```

Use Jakarta Validation imports and the configured framework's controller method validation support. Map validation failures and domain exceptions consistently in a global exception handler.

### Create and update rules

- Validate the scope exists and the caller may modify it.
- Validate property IDs and names, including duplicates within the submitted list.
- For null IDs, generate a new UUID and require a value.
- For supplied IDs, find the property using both the scope and property ID; reject unknown IDs.
- Allow an existing property's name, value and secret flag to change.
- For a non-secret value, store the supplied regular configuration value.
- Encrypt values marked as secret before persistence.
- Preserve an unchanged existing secret when its value is omitted and its flag remains true.
- Require an explicitly supplied value and appropriate authorization when changing a secret to a non-secret. Do not automatically decrypt and persist an existing secret as plaintext.
- Return DTOs with secret values redacted; never return database entities directly.

Case-insensitive name validation and duplicate property-name enforcement are business requirements, not automatically guaranteed by the proposed primary keys. Implement concurrency-safe constraints where required.

## Reactive implementation

### Publisher types

| Traditional Java / Spring MVC | Reactive Spring |
| --- | --- |
| `T` | `Mono<T>` |
| `List<T>` | `Flux<T>` or `Mono<List<T>>` |
| `ResponseEntity<T>` | `Mono<ResponseEntity<T>>` |
| `void` | `Mono<Void>` |

Use a reactive repository for database I/O:

```java
public interface ScopeRepository
        extends ReactiveCassandraRepository<Scope, UUID> {

    Mono<Boolean> existsByName(String name);
}
```

A create-scope service can validate duplicates and compose persistence:

```java
public Mono<ScopeResponse> createScope(CreateScopeRequest request) {
    return scopeRepository.existsByName(request.name())
        .flatMap(exists -> {
            if (exists) {
                return Mono.error(new ScopeAlreadyExistsException());
            }
            var scope = mapper.toEntity(request);
            scope.setId(UUID.randomUUID());
            return scopeRepository.save(scope);
        })
        .map(mapper::toResponse);
}
```

The example assumes a record-based request and existing mapper/exception types; adapt the accessor and helper names to your code. This check does not replace an atomic uniqueness strategy.

### Processing multiple properties

Keep a public bulk operation and a private operation for each property:

```java
public Flux<PropertyResponse> saveProperties(
        UUID scopeId, List<PropertyRequest> requests) {

    return scopeRepository.existsById(scopeId)
        .flatMapMany(exists -> {
            if (!exists) {
                return Flux.error(new ScopeNotFoundException());
            }
            return Flux.fromIterable(requests)
                .concatMap(request -> saveProperty(scopeId, request));
        });
}

private Mono<PropertyResponse> saveProperty(
        UUID scopeId, PropertyRequest request) {

    return request.id() == null
        ? createProperty(scopeId, request)
        : updateProperty(scopeId, request);
}
```

The controller collects the final list:

```java
@PutMapping
public Mono<ResponseEntity<List<PropertyResponse>>> saveProperties(
        @PathVariable UUID scopeId,
        @RequestBody @NotEmpty
        List<@NotNull @Valid PropertyRequest> requests) {

    return propertyService.saveProperties(scopeId, requests)
        .collectList()
        .map(ResponseEntity::ok);
}
```

`concatMap` processes individual asynchronous operations sequentially and preserves input order without blocking a thread while waiting. Once the behavior is tested, bounded-concurrency `flatMap` may be considered.

These examples illustrate reactive orchestration, not a complete implementation. Add request-size limits, business validation, authorization, encryption and error mapping before enabling the endpoints. A series of writes is not automatically one atomic transaction; earlier writes may succeed when a later operation fails. Design the response and retry behavior accordingly.

Avoid blocking database drivers, `.block()` and manual `.subscribe()` inside request handlers. If an existing integration is blocking, isolate it with an appropriate bounded scheduler or replace it with a genuinely asynchronous client. Use bounded collections and pagination for large responses.

## Security and secrets

The target security model consists of reactive authentication, scope-level authorization and encrypted sensitive configuration values.

- Configure reactive Spring Security using `SecurityWebFilterChain` and `ServerHttpSecurity`, rather than servlet-specific security classes.
- Use TLS for service traffic and secured Cassandra connections.
- Encrypt secret property values using authenticated encryption, such as AES-GCM, through a vetted provider or a managed key service. Use correct unique-nonce handling and a key rotation strategy; avoid designing custom cryptography.
- Keep the encryption key outside Cassandra and source control. Prefer a managed key service or secrets manager for deployed environments.
- Treat access keys as credentials: issue them securely, enforce scope permissions, support revocation/rotation and avoid logging them. Store a verification hash if retrieval of the original key is not required.
- Prevent request/response logging, entity/DTO `toString()` output or error reporting from revealing sensitive values.
- Distinguish the management API (redacted secrets) from any authorized application configuration delivery API (decryption under an explicit access policy).
- Do not expose decrypted secrets merely because a caller can retrieve ordinary properties.
- Treat plaintext-to-secret and secret-to-plaintext transitions as security-sensitive updates.

The encryption provider and complete security configuration are planned features. Do not use the current learning service to store real credentials until these protections and tests are in place.

## Testing

Use the project's Maven test command:

```bash
mvn clean verify
```

Or, if available:

```bash
./mvnw clean verify
```

| Tool | Intended use |
| --- | --- |
| JUnit 5 | Unit and integration tests |
| Mockito | Mock dependencies in isolated service tests |
| Reactor Test / StepVerifier | Assert publisher results, completion and errors |
| WebTestClient | Reactive REST API tests |
| Testcontainers | Run isolated Cassandra instances for integration tests |

Recommended test cases:

- Create a scope and retrieve the persisted row.
- Reject an invalid request and invalid scope name.
- Compare scope names with different capitalization.
- Verify audit timestamps and optimistic-lock failure behavior.
- Create a property with a generated identifier.
- Update a property without changing its primary key.
- Reject an invalid property ID or an ID belonging to another scope.
- Exercise all secret flag transitions and preserve unchanged secrets.
- Verify encrypted storage and ensure the management response never exposes a secret.
- Verify failure behavior for partial bulk saves and concurrent requests.

These tests are recommendations rather than a claim of existing coverage.

## Troubleshooting

| Problem | What to check |
| --- | --- |
| Connection refused on port 9042 | Docker container running, port published, Cassandra ready and contact points correct |
| Local datacenter mismatch | Run `SELECT data_center FROM system.local;` in cqlsh and match configuration |
| Keyspace does not exist | Create the keyspace before starting the application |
| Table does not exist | Enable the local `create-if-not-exists` setting or apply the schema migration; check active profile and entity scanning |
| Query rejected with an ALLOW FILTERING message | Check whether the query uses the primary key or a supported index; prefer query-driven modeling and the SAI index over unbounded filtering |
| Duplicate scopes with different capitalization | Confirm the index is case-insensitive; remember SAI does not enforce uniqueness |
| New mapped field does not exist | Add the missing column through a schema migration |
| Creation timestamp remains null | Enable reactive auditing and verify entity new-state detection (`@Version` or `Persistable`) |
| Optimistic locking failure | Reload the current entity, inspect its version and handle the conflict explicitly |
| HTTP 401 or 403 | Check the active Spring Security configuration and caller permissions |

If using an authenticated or TLS-enabled cluster, verify credentials and trusted certificates separately from ordinary connectivity.

## Development roadmap

- [x] Start Cassandra locally.
- [x] Establish a reactive connection from the application.
- [x] Implement and exercise initial scope creation.
- [ ] Finish indexed, case-insensitive name lookup and duplicate handling.
- [ ] Implement auditing, appropriate entity state detection and migration support.
- [ ] Complete scope retrieval.
- [ ] Implement bulk property creation and update.
- [ ] Implement property retrieval and removal.
- [ ] Introduce reactive authentication, scope authorization and access-key lifecycle management.
- [ ] Integrate an authenticated encryption provider and redact secrets.
- [ ] Add exception handling, concurrency strategies and idempotency where required.
- [ ] Add reactive tests, integration tests and API documentation.
- [ ] Add production deployment configuration, operational monitoring and schema migrations.

## References

- [Spring Boot documentation](https://docs.spring.io/spring-boot/)
- [Spring Boot 3.5 application properties reference](https://docs.spring.io/spring-boot/3.5/appendix/application-properties/) — check the corresponding reference for the Boot release used in this repository.
- [Spring WebFlux reference](https://docs.spring.io/spring-framework/reference/web/webflux.html)
- [Project Reactor reference](https://projectreactor.io/docs/core/release/reference/)
- [Spring Data for Apache Cassandra](https://docs.spring.io/spring-data/cassandra/reference/)
- [Cassandra schema management](https://docs.spring.io/spring-data/cassandra/reference/cassandra/schema-management.html)
- [Cassandra auditing configuration](https://docs.spring.io/spring-data/cassandra/reference/cassandra/auditing.html)
- [Apache Cassandra documentation](https://cassandra.apache.org/doc/stable/)
- [Storage-attached indexing (SAI)](https://cassandra.apache.org/doc/stable/cassandra/developing/cql/indexing/sai/sai-working-with.html)
- [Official Cassandra Docker image](https://hub.docker.com/_/cassandra)
- [Spring Security reactive applications](https://docs.spring.io/spring-security/reference/reactive/)
- [OWASP Cryptographic Storage Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Cryptographic_Storage_Cheat_Sheet.html)

