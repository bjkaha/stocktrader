package com.stocktrader.config;

import com.stocktrader.domain.crypto.AesGcmEncryptor;
import com.stocktrader.domain.vault.SecretService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Configuration
public class CryptoConfig {

    private static final String AES_ALGORITHM = "AES";

    @Bean
    public AesGcmEncryptor aesGcmEncryptor(SecretService secretService) {
        byte[] keyBytes = Base64.getDecoder().decode(secretService.readApplicationSecret("encryption.key"));
        return new AesGcmEncryptor(new SecretKeySpec(keyBytes, AES_ALGORITHM));
    }
}
