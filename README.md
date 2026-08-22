# stocktrader

Single-module Spring Boot project (currently a bare-bones skeleton).

## Structure

- `com.stocktrader.config` — Spring `@Configuration` classes, picked up via component scan of
  `com.stocktrader` (see [`StocktraderApplication`](src/main/java/com/stocktrader/app/StocktraderApplication.java)),
  e.g. [`VaultConfig`](src/main/java/com/stocktrader/config/VaultConfig.java), which just defines
  the `VaultTemplate` bean.
- `com.stocktrader.domain.vault` — plain service classes, e.g.
  [`SecretService`](src/main/java/com/stocktrader/domain/vault/SecretService.java), a `@Service`
  for reading KV v2 secrets (not wired to anything yet, in place for when DB credentials move into
  Vault).
- `com.stocktrader.app` — Spring MVC app entry point. Currently just exposes `GET /hello` →
  `"Hello"`.

## Tech stack

- Spring Boot 3.5.3 (Java 21 LTS)
- Gradle 9.6.1 (Groovy DSL)
- Spock 2.4-M6 for tests (see note below)
- Spring Vault 3.2.1 (`spring-vault-core`) for reading secrets from HashiCorp Vault
- Docker / Docker Compose

## Running locally (no Docker)

```bash
./gradlew bootRun
```

Then `curl http://localhost:10001/hello`.

Note: `SecretService` (see above) is still instantiated at startup even though nothing calls it
yet, which means a `VaultTemplate` bean gets constructed — this doesn't require Vault to actually
be reachable (the client is lazy), so this works fine without Vault running.

## Running the full stack with Docker Compose

```bash
docker compose up --build
```

This starts the app, reachable on
[http://localhost:10001/hello](http://localhost:10001/hello). Vault is no longer launched by this
project — point `VAULT_URI`, `VAULT_ROLE_ID`, and `VAULT_SECRET_ID` at a Vault instance (with an
AppRole configured) running elsewhere.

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
