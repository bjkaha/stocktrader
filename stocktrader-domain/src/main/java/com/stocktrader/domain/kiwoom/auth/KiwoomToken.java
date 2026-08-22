package com.stocktrader.domain.kiwoom.auth;

import java.time.Instant;

record KiwoomToken(String value, Instant expiresAt) {
}
