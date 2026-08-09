package com.stocktrader.domain.vault;

import org.springframework.stereotype.Service;
import org.springframework.vault.core.ReactiveVaultKeyValueOperations;
import org.springframework.vault.core.ReactiveVaultTemplate;
import org.springframework.vault.core.VaultKeyValueOperationsSupport.KeyValueBackend;
import org.springframework.vault.support.VaultResponse;
import reactor.core.publisher.Mono;

@Service
public class SecretService {

    private final ReactiveVaultKeyValueOperations keyValueOperations;

    public SecretService(ReactiveVaultTemplate vaultTemplate) {
        this.keyValueOperations = vaultTemplate.opsForKeyValue("secret", KeyValueBackend.KV_2);
    }

    public Mono<String> readSecret(String path, String key) {
        return keyValueOperations.get(path)
                .mapNotNull(VaultResponse::getData)
                .mapNotNull(data -> data.get(key))
                .map(Object::toString);
    }
}
