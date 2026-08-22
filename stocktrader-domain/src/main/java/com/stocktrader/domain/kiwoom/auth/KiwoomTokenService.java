package com.stocktrader.domain.kiwoom.auth;

import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Caches the Kiwoom OAuth token, transparently refreshes it once it's close to expiry,
 * and revokes the last issued token when the application shuts down.
 */
@Service
public class KiwoomTokenService {

    private static final Logger log = LoggerFactory.getLogger(KiwoomTokenService.class);
    private static final Duration REFRESH_BUFFER = Duration.ofSeconds(60);
    private static final Duration REVOKE_TIMEOUT = Duration.ofSeconds(5);

    private final KiwoomOAuthClient oAuthClient;
    private final AtomicReference<KiwoomToken> issuedToken = new AtomicReference<>();
    private final Mono<KiwoomToken> cachedToken;

    public KiwoomTokenService(KiwoomOAuthClient oAuthClient) {
        this.oAuthClient = oAuthClient;
        this.cachedToken = oAuthClient.issueToken()
                .doOnNext(issuedToken::set)
                .cache(KiwoomTokenService::ttlUntilRefresh, error -> Duration.ZERO, () -> Duration.ZERO);
    }

    public Mono<String> getAccessToken() {
        return cachedToken.map(KiwoomToken::value);
    }

    @PreDestroy
    void revokeIssuedToken() {
        KiwoomToken token = issuedToken.get();
        if (token == null) {
            return;
        }
        try {
            oAuthClient.revokeToken(token.value()).block(REVOKE_TIMEOUT);
        } catch (Exception e) {
            log.warn("Failed to revoke Kiwoom token on shutdown", e);
        }
    }

    private static Duration ttlUntilRefresh(KiwoomToken token) {
        Duration ttl = Duration.between(Instant.now(), token.expiresAt().minus(REFRESH_BUFFER));
        return ttl.isNegative() ? Duration.ZERO : ttl;
    }
}
