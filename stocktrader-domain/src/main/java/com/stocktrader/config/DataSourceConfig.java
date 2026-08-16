package com.stocktrader.config;

import com.stocktrader.domain.vault.SecretService;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;

@Configuration
public class DataSourceConfig {

    private static final String DATABASE_NAME = "stocktrader";

    @Primary
    @Bean
    public DataSource dataSource(SecretService secretService,
                                  @Value("${vault.database.secret-path}") String secretPath) {
        String host = secretService.readRequired(secretPath, "postgresql.host");
        String port = secretService.readRequired(secretPath, "postgresql.port");
        String username = secretService.readRequired(secretPath, "postgresql.username");
        String password = secretService.readRequired(secretPath, "postgresql.password");

        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl("jdbc:postgresql://%s:%s/%s".formatted(host, port, DATABASE_NAME));
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        return dataSource;
    }
}
