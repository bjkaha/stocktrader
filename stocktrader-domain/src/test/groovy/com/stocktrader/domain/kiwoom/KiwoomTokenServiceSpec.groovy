package com.stocktrader.domain.kiwoom

import com.stocktrader.domain.kiwoom.auth.KiwoomOAuthClient
import com.stocktrader.domain.kiwoom.auth.KiwoomToken
import com.stocktrader.domain.kiwoom.auth.KiwoomTokenService
import reactor.core.publisher.Mono
import spock.lang.Specification

import java.time.Duration
import java.time.Instant

class KiwoomTokenServiceSpec extends Specification {

    def oAuthClient = Mock(KiwoomOAuthClient)

    def "reuses the cached token while it's far from expiry"() {
        when:
        def service = new KiwoomTokenService(oAuthClient)
        def first = service.getAccessToken().block()
        def second = service.getAccessToken().block()

        then:
        1 * oAuthClient.issueToken() >> Mono.just(new KiwoomToken("tok-1", Instant.now().plus(Duration.ofHours(1))))
        first == "tok-1"
        second == "tok-1"
    }

    def "refreshes the token once it's within the refresh buffer"() {
        // oAuthClient.issueToken() is only ever called once, at construction time, to build
        // the cached Mono's recipe (mirroring the real WebClient call, which is a cold
        // publisher: each re-subscription re-runs it and fires a fresh HTTP request). A
        // near-expiry token forces the cache TTL to zero, so the second getAccessToken()
        // re-subscribes to that same recipe rather than replaying the first cached value.
        given:
        def tokens = [
                new KiwoomToken("tok-1", Instant.now().plus(Duration.ofSeconds(30))),
                new KiwoomToken("tok-2", Instant.now().plus(Duration.ofHours(1)))
        ].iterator()

        when:
        def service = new KiwoomTokenService(oAuthClient)
        def first = service.getAccessToken().block()
        def second = service.getAccessToken().block()

        then:
        1 * oAuthClient.issueToken() >> Mono.defer { Mono.just(tokens.next()) }
        first == "tok-1"
        second == "tok-2"
    }

    def "does not call revoke when no token has ever been issued"() {
        given:
        oAuthClient.issueToken() >> Mono.never()

        when:
        def service = new KiwoomTokenService(oAuthClient)
        service.revokeIssuedToken()

        then:
        0 * oAuthClient.revokeToken(_)
    }

    def "revokes the last issued token on shutdown"() {
        given:
        oAuthClient.issueToken() >> Mono.just(new KiwoomToken("tok-1", Instant.now().plus(Duration.ofHours(1))))
        def service = new KiwoomTokenService(oAuthClient)
        service.getAccessToken().block()

        when:
        service.revokeIssuedToken()

        then:
        1 * oAuthClient.revokeToken("tok-1") >> Mono.empty()
    }

    def "swallows a revoke failure instead of throwing"() {
        given:
        oAuthClient.issueToken() >> Mono.just(new KiwoomToken("tok-1", Instant.now().plus(Duration.ofHours(1))))
        oAuthClient.revokeToken(_) >> Mono.error(new RuntimeException("boom"))
        def service = new KiwoomTokenService(oAuthClient)
        service.getAccessToken().block()

        when:
        service.revokeIssuedToken()

        then:
        noExceptionThrown()
    }
}
