package com.stocktrader.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({VaultConfig.class, DataSourceConfig.class, QuestDbConfig.class, KiwoomConfig.class})
public class DomainConfig {
}
