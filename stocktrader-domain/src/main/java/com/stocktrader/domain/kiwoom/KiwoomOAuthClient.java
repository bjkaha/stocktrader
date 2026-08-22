package com.stocktrader.domain.kiwoom;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class KiwoomOAuthClient {

    private static final String TOKEN_PATH = "/oauth2/token";
    private static final String REVOKE_PATH = "/oauth2/revoke";
    private static final DateTimeFormatter EXPIRES_DT_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final ZoneId KOREA_ZONE = ZoneId.of("Asia/Seoul");

    private final WebClient webClient;
    private final KiwoomCredentials credentials;

    public KiwoomOAuthClient(WebClient.Builder webClientBuilder, String baseUrl, KiwoomCredentials credentials) {
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
        this.credentials = credentials;
    }

    Mono<KiwoomToken> issueToken() {
        TokenRequest request = new TokenRequest("client_credentials", credentials.appKey(), credentials.appSecret());
        return webClient.post()
                .uri(TOKEN_PATH)
                .header(HttpHeaders.CONTENT_TYPE, "application/json;charset=UTF-8")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(KiwoomTokenResponse.class)
                .handle((response, sink) -> {
                    if (response.returnCode() != 0) {
                        sink.error(new IllegalStateException(
                                "Failed to issue Kiwoom token: " + response.returnMsg()));
                        return;
                    }
                    Instant expiresAt = LocalDateTime.parse(response.expiresDt(), EXPIRES_DT_FORMAT)
                            .atZone(KOREA_ZONE)
                            .toInstant();
                    sink.next(new KiwoomToken(response.token(), expiresAt));
                });
    }

    Mono<Void> revokeToken(String token) {
        RevokeRequest request = new RevokeRequest(credentials.appKey(), credentials.appSecret(), token);
        return webClient.post()
                .uri(REVOKE_PATH)
                .header(HttpHeaders.CONTENT_TYPE, "application/json;charset=UTF-8")
                .bodyValue(request)
                .retrieve()
                .toBodilessEntity()
                .then();
    }

    private record TokenRequest(
            @JsonProperty("grant_type") String grantType,
            String appkey,
            @JsonProperty("secretkey") String secretKey) {
    }

    private record RevokeRequest(String appkey, @JsonProperty("secretkey") String secretKey, String token) {
    }
}
