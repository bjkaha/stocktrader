package com.stocktrader.app

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.web.reactive.server.WebTestClient
import spock.lang.Specification

@SpringBootTest
@AutoConfigureWebTestClient
class HelloControllerSpec extends Specification {

    @Autowired
    WebTestClient webTestClient

    def "GET /hello returns Hello"() {
        expect:
        webTestClient.get().uri("/hello")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String)
                .isEqualTo("Hello")
    }
}
