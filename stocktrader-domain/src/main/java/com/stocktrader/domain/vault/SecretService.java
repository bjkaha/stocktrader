package com.stocktrader.domain.vault;

import org.springframework.stereotype.Service;
import org.springframework.vault.core.VaultKeyValueOperations;
import org.springframework.vault.core.VaultKeyValueOperationsSupport.KeyValueBackend;
import org.springframework.vault.core.VaultTemplate;
import org.springframework.vault.support.VaultResponse;

import java.util.Optional;

@Service
public class SecretService {

    private final VaultKeyValueOperations keyValueOperations;

    public SecretService(VaultTemplate vaultTemplate) {
        this.keyValueOperations = vaultTemplate.opsForKeyValue("secret", KeyValueBackend.KV_2);
    }

    public Optional<String> readSecret(String path, String key) {
        VaultResponse response = keyValueOperations.get(path);
        if (response == null || response.getData() == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(response.getData().get(key)).map(Object::toString);
    }
}
