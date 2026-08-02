# stocktrader

Multi-module Spring Boot project (currently a bare-bones skeleton).

## Modules

- `stocktrader-domain` — empty `DomainConfig` (`@Configuration`), imported by `stocktrader-app`. No business logic or entities yet.
- `stocktrader-app` — Spring MVC app. Depends on `stocktrader-domain` and imports its config. Currently just exposes `GET /hello` → `"Hello"`.
- `stocktrader-nginx` — nginx reverse-proxy config/Dockerfile that fronts `stocktrader-app`.

## Tech stack

- Spring Boot 3.5.3 (Java 21 LTS)
- Gradle 9.6.1 (Groovy DSL)
- Spock 2.4-M6 for tests (see note below)
- Docker / Docker Compose

## Running locally (no Docker)

```bash
./gradlew :stocktrader-app:bootRun
```

Then `curl http://localhost:8080/hello`.

## Running the full stack with Docker Compose

```bash
docker compose up --build
```

This starts the app and nginx. Reachable through nginx on
[http://localhost/hello](http://localhost/hello).

## Tests

```bash
./gradlew test
```

## Note on the Spock version

Spock's latest fully-GA release (`2.3`) has a bug where its Spring integration can't detect
`@SpringBootTest` under Spring Framework 6 (used by Spring Boot 3.x) — see
[spockframework/spock#1541](https://github.com/spockframework/spock/issues/1541). The fix landed
in the `2.4` milestone line (no GA has shipped yet), so this project pins
`org.spockframework:spock-core`/`spock-spring` to `2.4-M6-groovy-4.0`, which is what real-world
Spock + Spring Boot 3.x projects currently use. Bump it once Spock ships a `2.4.0` GA.
