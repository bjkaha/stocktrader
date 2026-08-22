package com.stocktrader.domain.kiwoom;

import java.time.Instant;

record KiwoomToken(String value, Instant expiresAt) {
}
