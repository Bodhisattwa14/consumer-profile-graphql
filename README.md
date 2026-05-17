# Consumer Profile GraphQL Service

Spring Boot 3.5 / Java 17 service exposing a secured GraphQL API backed by an in-memory H2 database named `consumerProfile`.

## What is included

- GraphQL endpoint at `/graphql`
- GraphiQL UI at `/graphiql`
- H2 console at `/h2-console`
- JWT authentication endpoint at `/api/auth/token`
- `MnRDetail` table with `id` and JSON `value`
- Field-level JSON projection using dot-notation paths
- Global exception handling for REST and GraphQL

## Run

```bash
mvn spring-boot:run
```

## Get a token

```bash
curl -X POST http://localhost:8080/api/auth/token \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"apiuser\",\"password\":\"changeit\"}"
```

## GraphQL example

```graphql
query {
  mnRDetail(
    id: 1
    fields: ["profile.firstName", "preferences.notifications.email", "addresses.0.city"]
  )
}
```

## Sample mutation

```graphql
mutation {
  createMnRDetail(
    input: {
      value: "{ \"profile\": { \"firstName\": \"Nina\" }, \"preferences\": { \"language\": \"en\" } }"
    }
  ) {
    id
    value
  }
}
```
