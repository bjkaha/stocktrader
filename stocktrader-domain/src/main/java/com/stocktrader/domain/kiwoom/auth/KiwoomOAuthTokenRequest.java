package com.stocktrader.domain.kiwoom.auth;

import com.fasterxml.jackson.annotation.JsonProperty;

public record KiwoomOAuthTokenRequest(@JsonProperty("grant_type") String grantType,
                                      @JsonProperty("appkey") String appKey,
                                      @JsonProperty("secretkey") String secretKey) {
    public KiwoomOAuthTokenRequest(KiwoomCredentials credentials) {
        this("client_credentials", credentials.appKey(), credentials.appSecret());
    }
}
