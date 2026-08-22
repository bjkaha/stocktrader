package com.stocktrader.domain.crypto

import spock.lang.Specification

import javax.crypto.KeyGenerator
import javax.crypto.spec.SecretKeySpec

class AesGcmEncryptorSpec extends Specification {

    def encryptor = new AesGcmEncryptor(generateKey())

    def "decrypts what it encrypted"() {
        expect:
        encryptor.decrypt(encryptor.encrypt(plaintext)) == plaintext

        where:
        plaintext << ["", "a", "hello world", "안녕하세요 키움 appkey!@#", "x".repeat(1000)]
    }

    def "encrypting the same plaintext twice yields different ciphertext"() {
        given:
        def plaintext = "kiwoom appkey abc123"

        expect:
        encryptor.encrypt(plaintext) != encryptor.encrypt(plaintext)
    }

    def "fails to decrypt a tampered ciphertext"() {
        given:
        def encrypted = encryptor.encrypt("tamper test")
        def raw = Base64.decoder.decode(encrypted)
        raw[raw.length - 1] = (byte) (raw[raw.length - 1] ^ 0x01)
        def tampered = Base64.encoder.encodeToString(raw)

        when:
        encryptor.decrypt(tampered)

        then:
        thrown(IllegalStateException)
    }

    def "fails to decrypt with the wrong key"() {
        given:
        def encrypted = encryptor.encrypt("secret value")
        def otherEncryptor = new AesGcmEncryptor(generateKey())

        when:
        otherEncryptor.decrypt(encrypted)

        then:
        thrown(IllegalStateException)
    }

    private static SecretKeySpec generateKey() {
        def keyGenerator = KeyGenerator.getInstance("AES")
        keyGenerator.init(256)
        new SecretKeySpec(keyGenerator.generateKey().encoded, "AES")
    }
}
