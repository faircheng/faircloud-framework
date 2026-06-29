# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

FairCloud Framework is a company-level Spring Boot Starter framework providing unified dependency management and infrastructure components. It follows DDD (Domain-Driven Design) architectural patterns in its shared kernel.

- **Java version**: 23
- **Spring Boot version**: 4.1.0 (milestone release, requires `spring-milestones` repository)
- **Group ID**: `com.faircloud`
- **Current version**: `1.0-SNAPSHOT`

## Commands

```bash
# Build all modules
mvn clean install

# Run tests
mvn test

# Run a single test class
mvn test -Dtest=ClassName

# Skip tests during build
mvn clean install -DskipTests

# Build a specific module
mvn clean install -pl faircloud-shared-kernel
mvn clean install -pl faircloud-spring-boot-starters/faircloud-boot-starter-web
```

## Module Architecture

The project is a multi-module Maven project with a layered POM inheritance structure:

```
faircloud-framework (root aggregator)
├── faircloud-framework-dependencies  # BOM - version management only
├── faircloud-framework-parent        # Parent POM - plugins, common deps, repositories
├── faircloud-shared-kernel           # Core shared kernel (DDD building blocks)
└── faircloud-spring-boot-starters    # Aggregator for all starters
    ├── faircloud-boot-starter-web
    ├── faircloud-boot-starter-auth
    ├── faircloud-boot-starter-feign
    ├── faircloud-boot-starter-mybatis-plus
    ├── faircloud-boot-starter-catchlog
    ├── faircloud-boot-starter-audit
    ├── faircloud-boot-starter-crypto
    ├── faircloud-boot-starter-saga
    └── faircloud-boot-starter-storage
```

**POM inheritance**: `dependencies` → `parent` → `shared-kernel` / `starters` / individual starter modules.

**Key distinction**: `faircloud-framework-dependencies` is a pure BOM (no plugins, no deps). `faircloud-framework-parent` extends it and adds compiler plugins, Lombok, MapStruct, Guava, fastjson2, and test dependencies. Business services should use `faircloud-framework-parent` as their `<parent>`.

## Shared Kernel (DDD Building Blocks)

The `faircloud-shared-kernel` module defines the DDD abstractions used across all business services:

| Layer | Interface/Class | Purpose |
|-------|-----------------|---------|
| Domain | `Aggregate` | Base aggregate root; `raiseEvent()`/`getDomainEvents()` (clears list on read) |
| Domain | `DomainEvent` | Event interface with `getTopic()` + `getPayload()` |
| Domain | `DomainService` | Marker interface for domain services |
| Domain | `Repository<T extends Aggregate, ID>` | Generic repository: `save`, `delete`, `findById` |
| Domain | `Acl` | Anti-corruption layer marker interface |
| Domain | `ValueObject` | Base class for value objects |
| Application | `ApplicationService` | Marker interface for application services |
| Application | `CommandHandler<C extends Command, R>` | Handles write commands, extends `ApplicationService` |
| Application | `QueryHandler<Q extends Query, R>` | Handles queries, extends `ApplicationService` |
| Infrastructure | `DomainEventPublisher` | Publishes domain events |
| Infrastructure | `IdentifierGenerator` | Interface for custom ID generation (`nextId(): long`) |
| Model | `Response<T>` | Unified API response: `Response.success(data)` / `Response.fail(statusCode)` |
| Model | `PageResponse`, `PageResult`, `PageCursorResult` | Pagination models (offset + cursor-based) |
| Exception | `BusinessException` | Carries a `StatusCode` + i18n `args` |
| Exception | `Assert` | Static precondition helpers (`notNull`, `isNull`) that throw `BusinessException` |
| Exception | `StatusCode` interface / `StatusCodeEnum` | Hierarchical error codes (A=user, B=system, C=third-party) |
| Toolkit | `SecurityUtils` | ThreadLocal user context: `getUserId()`, `getAccountId()`, `getUsername()` |

`SecurityUtils` holds `UserInfo` (userId, accountId, username) in a `ThreadLocal`, returning anonymous defaults when no user is set. It is populated by `AuthInterceptor` from JWT claims and cleared in `afterCompletion`.

## Web Exception Handling Flow

The web starter uses a two-layer exception pipeline (order matters):

1. `GlobalExceptionFilter` (servlet filter, `Ordered.HIGHEST_PRECEDENCE`) wraps the filter chain and catches any `Exception` escaping it, delegating to `HandlerExceptionResolver`. This ensures exceptions thrown *before* the dispatcher (e.g. in other filters) still reach the advice.
2. `GlobalExceptionHandler` (`@RestControllerAdvice`) maps exceptions to the unified `Response<Void>` shape with a `StatusCode` and HTTP status:
   - `BusinessException` → `A0xxx` codes (BAD_REQUEST); message is **i18n-resolved** via `ResourceBundle` from `i18n/messages` (in `faircloud-boot-starter-web/src/main/resources/i18n/`), keyed by `StatusCode.getMsg()`, falling back to the enum message if no bundle entry exists.
   - `AuthenticationException` → `A0220` (UNAUTHORIZED), `AccessDeniedException` → `A0301` (FORBIDDEN) — implies Spring Security is on the classpath.
   - Validation / `HttpMessageNotReadableException` → `A0402` (BAD_REQUEST).
   - Fallback `Exception` → `B0001` (INTERNAL_SERVER_ERROR).

`BodyCacheFilter` (`HIGHEST_PRECEDENCE + 1`) wraps the request to allow the body to be read multiple times.

When adding new error cases, prefer extending `StatusCodeEnum` (or implementing `StatusCode`) and throwing via `Assert` / `BusinessException` so the global handler picks it up automatically.

## Starter Behaviors

**faircloud-boot-starter-auth**: Registers `AuthInterceptor` on `/**` (order 10). On each request it reads the `JwtAuthenticationToken` from `SecurityContextHolder`, extracts JWT claims (`sub` → userId, `account_id` → accountId, `preferred_username` → username), and stores them in `SecurityUtils`. Requires Spring Security OAuth2 Resource Server on the classpath.

**faircloud-boot-starter-feign**: Registers `FeignInterceptor` (propagates the incoming `Authorization` header to all downstream Feign calls) and `FeignErrorDecoder` (converts HTTP 400 responses from other services back into a `BusinessException` preserving the original `code`/`msg`).

**faircloud-boot-starter-mybatis-plus**: Registers a `MybatisPlusInterceptor` with `PaginationInnerInterceptor` (MySQL by default) and `CursorInnerInterceptor`. Use `PageUtils.page(PageRequest)` to build an `IPage`, `PageUtils.result(IPage)` for offset pagination, and `PageUtils.result(PageCursorQuery, List)` for cursor pagination (automatically handles `isTruncated`).

**faircloud-boot-starter-audit**: Enables `@EnableJpaAuditing`. Provides two JPA base classes: `AbstractPersistable<T>` (`@Id`), and `AbstractAuditable<T>` which extends it and adds `createdTime` / `updatedTime` populated automatically.

**faircloud-boot-starter-crypto**: Provides Chinese national cryptography (国密) algorithms SM2/SM3/SM4 via `EncryptEncoder`. Use `EncryptEncoderFactories.createDelegatingEncryptEncoder()` to get a delegating encoder (default: SM2). The `{algorithm}ciphertext` prefix format mirrors Spring Security's `DelegatingPasswordEncoder`.

**faircloud-boot-starter-saga**: Outbox pattern implementation using JPA + RocketMQ Spring Boot Starter. Enables `@EnableScheduling` for polling the outbox table.

**faircloud-boot-starter-storage**: Configures a `StorageService` bean based on `storage.provider` (`local`, `oss`, or `minio`). Config properties live under `storage.local.*`, `storage.oss.*`, and `storage.minio.*`. The `StorageService` interface: `putObject`, `getObject`, `deleteObject`, `exists`, `getUrl`, `getPresignedUrl`.

**faircloud-boot-starter-catchlog**: Skeleton module for API request and method execution logging (not yet implemented).

## Starter Auto-Configuration Convention

Each starter follows the Spring Boot 3.x auto-configuration pattern:

1. A `*AutoConfiguration` class annotated with `@AutoConfiguration` in `<root-package>.spring.autoconfigure`
2. Registered via `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` (Spring Boot 3+ style, not `spring.factories`)
3. Beans are registered conditionally using `@ConditionalOnMissingBean` so consuming apps can override

When adding a new starter:
- Create the module under `faircloud-spring-boot-starters/`
- Add it as a `<module>` in `faircloud-spring-boot-starters/pom.xml`
- Add its version declaration in `faircloud-framework-dependencies/pom.xml`
- Create the `AutoConfiguration.imports` file pointing to your auto-config class

## Key Libraries and Tools

- **Lombok**: used globally (provided by parent POM); annotation processor pre-configured
- **MapStruct**: for DTO/mapper conversions; processor configured alongside Lombok in `maven-compiler-plugin`
- **fastjson2**: default JSON library
- **Guava**: available globally
- **Knife4j / OpenAPI 3**: for API documentation (Jakarta namespace)
- **MyBatis-Plus 3.5.16**: with custom `CursorInnerInterceptor` for cursor-based pagination
- **Virtual threads**: enabled by default (`spring.threads.virtual.enabled=true` in parent POM)

## Code Conventions

- Package roots follow the module name: `com.faircloud.web.*`, `com.faircloud.auth.*`, `com.faircloud.mybatis.*`, etc.
- Shared kernel uses `com.faircloud.shared.*`
- Comments and Javadoc are written in Chinese (中文)
- Status codes follow the Alibaba error code specification: `A*` (client), `B*` (system), `C*` (third-party)
