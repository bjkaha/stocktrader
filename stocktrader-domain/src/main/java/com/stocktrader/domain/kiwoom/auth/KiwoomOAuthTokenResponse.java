package com.stocktrader.domain.kiwoom.auth;

import com.fasterxml.jackson.annotation.JsonProperty;

public record KiwoomOAuthTokenResponse(
        @JsonProperty("return_code") int returnCode,
        @JsonProperty("return_msg") String returnMsg,
        @JsonProperty("token_type") String tokenType,
        @JsonProperty("token") String token,
        @JsonProperty("expires_dt") String expiresDt
) {
}
