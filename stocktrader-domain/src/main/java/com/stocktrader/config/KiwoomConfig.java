package com.stocktrader.config;

import com.stocktrader.domain.kiwoom.auth.KiwoomCredentials;
import com.stocktrader.domain.vault.SecretService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KiwoomConfig {

    @Bean
    public KiwoomCredentials kiwoomCredentials(SecretService secretService) {
        String appKey = secretService.readApplicationSecret("kiwoom.auth.appkey");
        String appSecret = secretService.readApplicationSecret("kiwoom.auth.appsecret");
        return new KiwoomCredentials(appKey, appSecret);
    }
}
