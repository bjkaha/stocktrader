package com.stocktrader.app;

import com.stocktrader.config.DomainConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import(DomainConfig.class)
public class StocktraderApplication {

    public static void main(String[] args) {
        SpringApplication.run(StocktraderApplication.class, args);
    }
}
