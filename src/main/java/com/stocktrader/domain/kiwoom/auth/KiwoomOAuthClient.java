package com.stocktrader.domain.kiwoom.auth;

import com.stocktrader.domain.kiwoom.KiwoomProperties;
import com.stocktrader.domain.utility.DateTimeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Instant;

@Component
public class KiwoomOAuthClient {
    private static final Logger log = LoggerFactory.getLogger(KiwoomOAuthClient.class);

    private final WebClient webClient;
    private final KiwoomCredentials credentials;

    public KiwoomOAuthClient(WebClient.Builder webClientBuilder,
                             KiwoomCredentials credentials,
                             KiwoomProperties properties) {
        this.webClient = webClientBuilder.baseUrl(properties.getBaseUrl()).build();
        this.credentials = credentials;
    }

    Mono<KiwoomToken> issueToken() {
        return webClient.post()
                .uri("/oauth2/token")
                .header(HttpHeaders.CONTENT_TYPE, "application/json;charset=UTF-8")
                .bodyValue(new KiwoomOAuthTokenRequest(credentials))
                .retrieve()
                .bodyToMono(KiwoomOAuthTokenResponse.class)
                .handle((response, sink) -> {
                    if (response.returnCode() != 0) {
                        sink.error(new IllegalStateException("Failed to issue Kiwoom token: " + response.returnMsg()));
                        return;
                    }
                    Instant expiresAt = DateTimeUtils.parseToInstant(response.expiresDt());
                    sink.next(new KiwoomToken(response.token(), expiresAt));
                    log.info("Kiwoom token issued.");
                });
    }

    Mono<Void> revokeToken(String token) {
        return webClient.post()
                .uri("/oauth2/revoke")
                .header(HttpHeaders.CONTENT_TYPE, "application/json;charset=UTF-8")
                .bodyValue(new KiwoomOAuthRevokeRequest(credentials, token))
                .retrieve()
                .bodyToMono(KiwoomOAuthRevokeResponse.class)
                .handle((response, sink) -> {
                    if (response.returnCode() != 0) {
                        sink.error(new IllegalStateException("Failed to revoke Kiwoom token: " + response.returnMsg()));
                        return;
                    }
                    log.info("Kiwoom token revoked.");
                    sink.complete();
                });
    }
}
