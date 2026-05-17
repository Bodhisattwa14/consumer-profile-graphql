# AGENTS.md

## Purpose

This repository contains a performance-oriented Spring Boot 3.5 / Java 17 GraphQL service secured with JWT and backed by an in-memory H2 database.

## Architecture Rules

1. Keep package boundaries clear: `config`, `controller`, `service`, `repository`, `model`, `security`, `exception`, `dto`, `support`.
2. Put business logic in services, not in GraphQL controllers or filters.
3. Keep GraphQL schema-first. Update `src/main/resources/graphql/schema.graphqls` before controller changes.
4. Preserve stateless JWT authentication. Do not introduce server-side HTTP session state.
5. Keep `spring.jpa.open-in-view=false`.
6. Treat `MnRDetail.value` as JSON content and validate it before persistence.
7. Prefer read-only transactions for query paths and narrow write transactions for mutations.
8. Reuse shared infrastructure beans such as `ObjectMapper`; do not instantiate expensive serializers repeatedly in request paths.
9. Route REST exceptions through `RestGlobalExceptionHandler` and GraphQL exceptions through `GraphQlGlobalExceptionHandler`.
10. Keep H2 compatibility for local development unless a migration story is explicitly introduced.

## Feature Development Guidelines

1. For new GraphQL queries and mutations, add schema definitions first, then controller methods, then service logic, then tests.
2. For new JSON projection behavior, keep path parsing iterative and avoid unnecessary full-document transformations.
3. If a future feature requires partial updates, prefer targeted JSON merge logic over full read-modify-write copies where possible.
4. If authentication expands beyond the in-memory user, move to a dedicated user store without weakening JWT validation.
5. If the database changes from H2 to a persistent engine, keep repository contracts stable and isolate vendor-specific JSON storage changes behind the model/converter layer.

## Testing Standards

1. Add at least one happy-path test and one failure-path test for each new GraphQL capability.
2. Cover authentication behavior for secured endpoints.
3. Avoid brittle tests that depend on row ordering unless the query explicitly sorts.

## Operational Notes

1. Default demo credentials live in configuration for local development only.
2. Replace the JWT secret and demo password before any shared or production deployment.
3. Keep the H2 console disabled outside local development profiles.
