# Spring Base: a template for Spring Boot REST services

A starting point for REST services on Spring Boot 2.4 and Java 8. It has no business logic: it wires
together the parts most services need, so a new project can begin with its own entities and resources.

## What is included

| Area | Implementation |
| --- | --- |
| REST API | JAX-RS (Jersey) under `/api`, Bean Validation, exceptions mapped to HTTP statuses |
| Security | Keycloak bearer tokens, plus endpoints for login, token refresh and logout |
| API documentation | OpenAPI document and Swagger UI |
| Persistence | Spring Data JPA, Flyway, in-memory H2; the PostgreSQL driver is on the classpath |
| Caching | Spring Cache, Ehcache as the Hibernate second-level cache |
| Messaging | JMS topics on an embedded ActiveMQ broker, JSON messages |
| HTTP clients | OpenFeign with JAX-RS annotations; adds a client token to outgoing calls |
| Operations | Actuator, Logback (a Graylog appender is prepared but commented out) |

## Requirements

- JDK 8 or 11. JDK 17 does not work, because the Lombok version in use does not support it.
- Maven 3
- Keycloak with the legacy `/auth` path, for anything that needs a login. The application starts
  without it.

## Getting started

Build:

```
mvn clean package
```

Run:

```
java -jar target/app.jar
```

The application listens on port 8080. To work without Keycloak, switch security off with the
`testing` profile:

```
java -jar target/app.jar --spring.profiles.active=testing
```

`mvn spring-boot:run` also works and opens a remote debugging port, 9090.

## Configuration

The settings are in `src/main/resources/application.yml`. Set the Keycloak connection with environment
variables, and do not commit real secrets:

| Variable | Meaning |
| --- | --- |
| `KEYCLOAK_AUTH_SERVER_URL` | Base URL with a trailing slash, for example `http://localhost:9080/auth/` |
| `KEYCLOAK_REALM` | Realm name |
| `KEYCLOAK_RESOURCE` | Client id |
| `KEYCLOAK_CREDENTIALS_SECRET` | Client secret |

The Keycloak client must allow the direct access (password) grant for `/api/login` to work.

### Profiles

| Profile | Security |
| --- | --- |
| `staging` (default) | `/api/**` needs a token, except login, refresh, logout and the OpenAPI document |
| `testing` | Everything is open. For local work only |

One of the two must be active.

## Endpoints

| Method and path | Purpose |
| --- | --- |
| `POST /api/login` | Takes `{"login": "...", "password": "..."}`, returns `accessToken` and `refreshToken` |
| `POST /api/refresh` | Takes `{"token": "<refresh token>"}`, returns a new pair of tokens |
| `POST /api/logout` | Takes `{"token": "<refresh token>"}`, ends the session |
| `GET /api/users/self` | Name, email, roles and groups of the current user |
| `GET /api/openapi.json` | OpenAPI document |
| `GET /swagger-ui.html` | Swagger UI |
| `GET /actuator` | Actuator endpoints |

Send the access token as `Authorization: Bearer <token>`.

## Project structure

```
src/main/java/com/github/vndovr
├── Application.java       entry point and Jersey registration
├── JMSConfiguration.java  topics and JSON messages
├── JAXRSContract.java     JAX-RS annotations for Feign clients
├── authentication         login, refresh and logout
├── user                   current user, Keycloak user search client
└── common
    ├── exception          exceptions with an HTTP status
    ├── jaxrs              CORS, Feign token interceptor, shared DTOs
    ├── mapper             exception to HTTP response mapping
    └── security           Keycloak configuration, current user (LoginContext)
```

## Extending it

- **REST resource:** annotate the class with `@Controller` and `@Path`, and register it in the
  `Application` constructor. Jersey does not pick it up otherwise.
- **Entity:** extend `DomainObject` to get the id, timestamps and optimistic locking.
- **Database schema:** add Flyway migrations to `src/main/resources/db/migration`. Hibernate does not
  create tables.
- **Search:** build conditions with `GenericSpecification.of(new SearchCriteria(...), Entity.class)`.

## Before production

The defaults are meant for local development. At least change these:

- All actuator endpoints are exposed without authentication.
- The H2 console is enabled.
- CORS allows any origin.
- The database is in memory, so data is lost on restart.
- Spring Boot 2.4 and the Keycloak adapters no longer receive updates.

There are no automated tests yet.

## License

[GNU General Public License v3.0](LICENSE)
