package com.stocktrader.domain.vault;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.vault.core.ReactiveVaultKeyValueOperations;
import org.springframework.vault.core.ReactiveVaultTemplate;
import org.springframework.vault.core.VaultKeyValueOperationsSupport.KeyValueBackend;
import org.springframework.vault.support.VaultResponse;
import reactor.core.publisher.Mono;

import java.util.Map;

@Service
public class SecretService {

    private final ReactiveVaultKeyValueOperations keyValueOperations;
    private final String databaseSecretPath;
    private final String applicationSecretPath;

    public SecretService(ReactiveVaultTemplate vaultTemplate,
                          @Value("${vault.secret-paths.database}") String databaseSecretPath,
                          @Value("${vault.secret-paths.application}") String applicationSecretPath) {
        this.keyValueOperations = vaultTemplate.opsForKeyValue("secret", KeyValueBackend.KV_2);
        this.databaseSecretPath = databaseSecretPath;
        this.applicationSecretPath = applicationSecretPath;
    }

    /**
     * Blocks for use at application startup (e.g. building a DataSource bean), not on a request path.
     *
     * @param key top-level key, or dot-separated path (e.g. "postgresql.host") to a nested value
     */
    public String readDatabaseSecret(String key) {
        return readRequired(databaseSecretPath, key);
    }

    /**
     * Blocks for use at application startup, not on a request path.
     *
     * @param key top-level key, or dot-separated path to a nested value
     */
    public String readApplicationSecret(String key) {
        return readRequired(applicationSecretPath, key);
    }

    private Mono<String> readSecret(String path, String key) {
        return keyValueOperations.get(path)
                .mapNotNull(VaultResponse::getData)
                .mapNotNull(data -> resolve(data, key))
                .map(Object::toString);
    }

    private String readRequired(String path, String key) {
        return readSecret(path, key)
                .blockOptional()
                .orElseThrow(() -> new IllegalStateException(
                        "Missing Vault secret '%s' at path '%s'".formatted(key, path)));
    }

    private static Object resolve(Map<String, Object> data, String key) {
        if (data.containsKey(key)) {
            return data.get(key);
        }
        Object value = data;
        for (String segment : key.split("\\.")) {
            if (!(value instanceof Map<?, ?> map)) {
                return null;
            }
            value = map.get(segment);
        }
        return value;
    }
}
