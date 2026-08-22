package com.stocktrader.domain.kiwoom.auth

import com.stocktrader.domain.kiwoom.KiwoomProperties
import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpHandler
import com.sun.net.httpserver.HttpServer
import org.springframework.web.reactive.function.client.WebClient
import spock.lang.Specification

import java.nio.charset.StandardCharsets

class KiwoomOAuthClientSpec extends Specification {

    HttpServer server
    String baseUrl
    String capturedContentType
    String capturedBody
    String stubbedResponse

    def setup() {
        server = HttpServer.create(new InetSocketAddress(0), 0)
        def handler = { HttpExchange exchange ->
            capturedContentType = exchange.requestHeaders.getFirst("Content-Type")
            capturedBody = new String(exchange.requestBody.readAllBytes(), StandardCharsets.UTF_8)
            def bytes = stubbedResponse.getBytes(StandardCharsets.UTF_8)
            exchange.responseHeaders.add("Content-Type", "application/json;charset=UTF-8")
            exchange.sendResponseHeaders(200, bytes.length)
            exchange.responseBody.write(bytes)
            exchange.close()
        } as HttpHandler
        server.createContext("/oauth2/token", handler)
        server.createContext("/oauth2/revoke", handler)
        server.start()
        baseUrl = "http://localhost:${server.address.port}"
    }

    def cleanup() {
        server.stop(0)
    }

    private KiwoomOAuthClient newClient() {
        new KiwoomOAuthClient(WebClient.builder(), new KiwoomCredentials("APPKEY123", "APPSECRET456"), new KiwoomProperties(baseUrl))
    }

    def "issueToken sends the spec-shaped request and parses a successful response"() {
        given:
        stubbedResponse = '''{
            "expires_dt": "20260823164318",
            "return_msg": "정상적으로 처리되었습니다",
            "token_type": "Bearer",
            "return_code": 0,
            "token": "lrA8nXgO1oQBkIOjDB__pkQHRfY3iw8zYjfJZb9tTJW1koJa2geHINXlEAj36raqqacUFUZSIOALgLhHsPDqCw"
        }'''

        when:
        def token = newClient().issueToken().block()

        then:
        capturedContentType == "application/json;charset=UTF-8"
        capturedBody == '{"grant_type":"client_credentials","appkey":"APPKEY123","secretkey":"APPSECRET456"}'
        token.value() == "lrA8nXgO1oQBkIOjDB__pkQHRfY3iw8zYjfJZb9tTJW1koJa2geHINXlEAj36raqqacUFUZSIOALgLhHsPDqCw"
        // 2026-08-23T16:43:18 in Asia/Seoul (UTC+9) == 2026-08-23T07:43:18Z
        token.expiresAt().toString() == "2026-08-23T07:43:18Z"
    }

    def "issueToken fails when the API reports a non-zero return_code"() {
        given:
        stubbedResponse = '''{
            "expires_dt": "20260823164318",
            "return_msg": "모의투자 미신청 계좌입니다",
            "token_type": "Bearer",
            "return_code": 1,
            "token": ""
        }'''

        when:
        newClient().issueToken().block()

        then:
        def ex = thrown(IllegalStateException)
        ex.message.contains("모의투자 미신청 계좌입니다")
    }

    def "revokeToken sends appkey, secretkey and the token being revoked"() {
        given:
        stubbedResponse = '{"return_msg":"정상적으로 처리되었습니다","return_code":0}'

        when:
        newClient().revokeToken("tok-abc").block()

        then:
        capturedContentType == "application/json;charset=UTF-8"
        capturedBody == '{"appkey":"APPKEY123","secretkey":"APPSECRET456","token":"tok-abc"}'
    }

    def "revokeToken fails when the API reports a non-zero return_code"() {
        given:
        stubbedResponse = '{"return_msg":"이미 폐기된 토큰입니다","return_code":1}'

        when:
        newClient().revokeToken("tok-abc").block()

        then:
        def ex = thrown(IllegalStateException)
        ex.message.contains("이미 폐기된 토큰입니다")
    }
}
