package com.stocktrader.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.stocktrader")
public class StocktraderApplication {

    public static void main(String[] args) {
        SpringApplication.run(StocktraderApplication.class, args);
    }
}
