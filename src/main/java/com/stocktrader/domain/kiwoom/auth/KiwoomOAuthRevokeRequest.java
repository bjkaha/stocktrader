package com.stocktrader.domain.kiwoom.auth;

import com.fasterxml.jackson.annotation.JsonProperty;

public record KiwoomOAuthRevokeRequest(
        @JsonProperty("appkey") String appKey,
        @JsonProperty("secretkey") String secretKey,
        @JsonProperty("token") String token
) {
    public KiwoomOAuthRevokeRequest(KiwoomCredentials credentials, String token) {
        this(credentials.appKey(), credentials.appSecret(), token);
    }
}
