package com.stocktrader.domain.kiwoom;

import com.fasterxml.jackson.annotation.JsonProperty;

record KiwoomTokenResponse(
        @JsonProperty("return_code") int returnCode,
        @JsonProperty("return_msg") String returnMsg,
        @JsonProperty("token_type") String tokenType,
        String token,
        @JsonProperty("expires_dt") String expiresDt) {
}
