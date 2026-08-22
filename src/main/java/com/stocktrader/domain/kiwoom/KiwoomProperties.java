package com.stocktrader.domain.kiwoom;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class KiwoomProperties {
    private final String baseUrl;

    public KiwoomProperties(@Value("${kiwoom.base-url}") String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getBaseUrl() {
        return baseUrl;
    }
}
