package com.stocktrader.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(VaultConfig.class)
@ComponentScan(basePackages = "com.stocktrader.domain")
public class DomainConfig {
}
