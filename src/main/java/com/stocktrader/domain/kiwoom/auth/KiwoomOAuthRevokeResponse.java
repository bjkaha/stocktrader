package com.stocktrader.domain.kiwoom.auth;

import com.fasterxml.jackson.annotation.JsonProperty;

public record KiwoomOAuthRevokeResponse(
        @JsonProperty("return_code") int returnCode,
        @JsonProperty("return_msg") String returnMsg
) {
}
