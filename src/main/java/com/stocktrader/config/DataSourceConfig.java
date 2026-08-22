package com.stocktrader.config;

import com.stocktrader.domain.vault.SecretService;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;

@Configuration
public class DataSourceConfig {

    private static final String DATABASE_NAME = "stocktrader";

    @Primary
    @Bean
    public DataSource dataSource(SecretService secretService) {
        String host = secretService.readDatabaseSecret("postgresql.host");
        String port = secretService.readDatabaseSecret("postgresql.port");
        String username = secretService.readDatabaseSecret("postgresql.username");
        String password = secretService.readDatabaseSecret("postgresql.password");

        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl("jdbc:postgresql://%s:%s/%s".formatted(host, port, DATABASE_NAME));
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        return dataSource;
    }
}
