package com.stocktrader.domain.vault;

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

    public SecretService(ReactiveVaultTemplate vaultTemplate) {
        this.keyValueOperations = vaultTemplate.opsForKeyValue("secret", KeyValueBackend.KV_2);
    }

    /**
     * @param key top-level key, or dot-separated path (e.g. "postgresql.host") to a nested value
     */
    public Mono<String> readSecret(String path, String key) {
        return keyValueOperations.get(path)
                .mapNotNull(VaultResponse::getData)
                .mapNotNull(data -> resolve(data, key))
                .map(Object::toString);
    }

    /**
     * Blocks for use at application startup (e.g. building a DataSource bean), not on a request path.
     */
    public String readRequired(String path, String key) {
        return readSecret(path, key)
                .blockOptional()
                .orElseThrow(() -> new IllegalStateException(
                        "Missing Vault secret '%s' at path '%s'".formatted(key, path)));
    }

    private static Object resolve(Map<String, Object> data, String key) {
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
