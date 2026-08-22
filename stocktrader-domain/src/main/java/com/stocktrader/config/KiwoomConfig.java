package com.stocktrader.config;

import com.stocktrader.domain.kiwoom.KiwoomCredentials;
import com.stocktrader.domain.kiwoom.KiwoomOAuthClient;
import com.stocktrader.domain.kiwoom.KiwoomTokenService;
import com.stocktrader.domain.vault.SecretService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class KiwoomConfig {

    @Bean
    public KiwoomCredentials kiwoomCredentials(SecretService secretService) {
        String appKey = secretService.readApplicationSecret("kiwoom.auth.appkey");
        String appSecret = secretService.readApplicationSecret("kiwoom.auth.appsecret");
        return new KiwoomCredentials(appKey, appSecret);
    }

    @Bean
    public KiwoomOAuthClient kiwoomOAuthClient(WebClient.Builder webClientBuilder,
                                                KiwoomCredentials kiwoomCredentials,
                                                @Value("${kiwoom.base-url}") String baseUrl) {
        return new KiwoomOAuthClient(webClientBuilder, baseUrl, kiwoomCredentials);
    }

    @Bean
    public KiwoomTokenService kiwoomTokenService(KiwoomOAuthClient kiwoomOAuthClient) {
        return new KiwoomTokenService(kiwoomOAuthClient);
    }
}
