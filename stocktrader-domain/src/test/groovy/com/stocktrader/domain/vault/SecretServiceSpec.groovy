package com.stocktrader.domain.vault

import org.springframework.vault.core.ReactiveVaultKeyValueOperations
import org.springframework.vault.core.ReactiveVaultTemplate
import org.springframework.vault.support.VaultResponse
import reactor.core.publisher.Mono
import spock.lang.Specification

class SecretServiceSpec extends Specification {

    def keyValueOperations = Mock(ReactiveVaultKeyValueOperations)
    def vaultTemplate = Mock(ReactiveVaultTemplate) {
        opsForKeyValue(_, _) >> keyValueOperations
    }

    def secretService = new SecretService(vaultTemplate, "stocktrader/database", "stocktrader/application")

    def "reads a nested dot-path value"() {
        given:
        keyValueOperations.get("stocktrader/database") >> Mono.just(responseWithData([postgresql: [host: "db.internal"]]))

        expect:
        secretService.readDatabaseSecret("postgresql.host") == "db.internal"
    }

    def "reads a flat key that itself contains a literal dot"() {
        given:
        keyValueOperations.get("stocktrader/application") >> Mono.just(responseWithData(["hello.world": "123"]))

        expect:
        secretService.readApplicationSecret("hello.world") == "123"
    }

    def "routes database and application reads to their own paths"() {
        given:
        keyValueOperations.get("stocktrader/database") >> Mono.just(responseWithData([key: "db-value"]))
        keyValueOperations.get("stocktrader/application") >> Mono.just(responseWithData([key: "app-value"]))

        expect:
        secretService.readDatabaseSecret("key") == "db-value"
        secretService.readApplicationSecret("key") == "app-value"
    }

    def "throws when the vault response has no data"() {
        given:
        keyValueOperations.get("stocktrader/database") >> Mono.empty()

        when:
        secretService.readDatabaseSecret("postgresql.host")

        then:
        def ex = thrown(IllegalStateException)
        ex.message.contains("postgresql.host")
        ex.message.contains("stocktrader/database")
    }

    def "throws when the key is absent from the secret"() {
        given:
        keyValueOperations.get("stocktrader/database") >> Mono.just(responseWithData([postgresql: [host: "db.internal"]]))

        when:
        secretService.readDatabaseSecret("postgresql.missing")

        then:
        thrown(IllegalStateException)
    }

    private static VaultResponse responseWithData(Map<String, Object> data) {
        def response = new VaultResponse()
        response.setData(data)
        response
    }
}
