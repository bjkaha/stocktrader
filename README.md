# stocktrader

Multi-module Spring Boot project (currently a bare-bones skeleton).

## Modules

- `stocktrader-domain` — split into two packages:
  - `com.stocktrader.config` — Spring `@Configuration` classes:
    [`DomainConfig`](stocktrader-domain/src/main/java/com/stocktrader/config/DomainConfig.java)
    (imported by `stocktrader-app`) component-scans `com.stocktrader.domain` for services and
    imports [`VaultConfig`](stocktrader-domain/src/main/java/com/stocktrader/config/VaultConfig.java),
    which just defines the `VaultTemplate` bean.
  - `com.stocktrader.domain.vault` — plain service classes, e.g.
    [`SecretService`](stocktrader-domain/src/main/java/com/stocktrader/domain/vault/SecretService.java),
    a `@Service` for reading KV v2 secrets (not wired to anything yet, in place for when DB
    credentials move into Vault).
- `stocktrader-app` — Spring MVC app. Depends on `stocktrader-domain` and imports its config.
  Currently just exposes `GET /hello` → `"Hello"`.
- `stocktrader-nginx` — nginx reverse-proxy config/Dockerfile that fronts `stocktrader-app`.
- `stocktrader-vault` — HashiCorp Vault running in "production mode" (raft storage, TLS-disabled
  listener, auto init/unseal — see caveats below) for local Docker use.

## Tech stack

- Spring Boot 3.5.3 (Java 21 LTS)
- Gradle 9.6.1 (Groovy DSL)
- Spock 2.4-M6 for tests (see note below)
- Spring Vault 3.2.1 (`spring-vault-core`) for reading secrets from HashiCorp Vault
- Docker / Docker Compose

## Running locally (no Docker)

```bash
./gradlew :stocktrader-app:bootRun
```

Then `curl http://localhost:8080/hello`.

Note: `SecretService` (see above) is still instantiated at startup even though nothing calls it
yet, which means a `VaultTemplate` bean gets constructed — this doesn't require Vault to actually
be reachable (the client is lazy), so this works fine without Vault running.

## Running the full stack with Docker Compose

```bash
docker compose up --build
```

This starts Vault, the app, and nginx. The app is reachable through nginx on
[http://localhost/hello](http://localhost/hello). The Vault UI is reachable directly at
[http://localhost:8200/ui](http://localhost:8200/ui).

### Vault: "production mode", locally

Unlike Vault's dev mode, this uses real (raft) storage backed by a Docker volume, so data survives
container restarts. Production Vault also doesn't auto-mount a `secret/` KV engine or come with any
secrets in it the way dev mode does — [stocktrader-vault/entrypoint.sh](stocktrader-vault/entrypoint.sh)
automates that part too, for convenience:

- First boot: runs `vault operator init` + `vault operator unseal`, and enables a `kv-v2` engine at
  `secret/` (empty for now — nothing seeded into it).
- Every boot: unseals using the same key, prints the root token to
  `docker logs stocktrader-vault-1` (also at `/vault/data/init.json` and, more permissively,
  `/vault/data/root_token`, both inside the `stocktrader-vault-data` volume).

**This auto-init/unseal is a local-only convenience, not a production practice.** Real production
Vault should never have its unseal key sitting in a file next to the data it protects — use a
proper auto-unseal mechanism (cloud KMS, HSM) or have trusted operators run `vault operator unseal`
by hand with their own key shares. This setup is only reasonable because it's a throwaway instance
on your own machine.

TLS is disabled on the listener for simplicity, since it's only reachable on localhost/the Docker
network here — a real deployment would need a real TLS listener.

### How stocktrader-app gets its Vault token

Not used by any endpoint yet, but already wired up for when it is: `stocktrader-app`'s
[entrypoint.sh](stocktrader-app/entrypoint.sh) mounts the same `stocktrader-vault-data` volume
read-only, waits for `/vault-data/root_token` to appear, and exports it as `VAULT_TOKEN` before
starting the jar — so `docker compose up` needs no manual step to wire the app to Vault.

**Using the Vault root token from the app is also a local-only shortcut.** A real app should
authenticate with a narrowly-scoped AppRole/token limited to the paths it actually needs, not the
root token.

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
