package com.stocktrader.config;

import com.stocktrader.domain.vault.SecretService;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class DataSourceConfig {

    private static final String DATABASE_NAME = "stocktrader";

    @Bean
    public DataSource dataSource(SecretService secretService,
                                  @Value("${vault.database.secret-path}") String secretPath) {
        String host = readRequiredSecret(secretService, secretPath, "postgresql.host");
        String port = readRequiredSecret(secretService, secretPath, "postgresql.port");
        String username = readRequiredSecret(secretService, secretPath, "postgresql.username");
        String password = readRequiredSecret(secretService, secretPath, "postgresql.password");

        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl("jdbc:postgresql://%s:%s/%s".formatted(host, port, DATABASE_NAME));
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        return dataSource;
    }

    private static String readRequiredSecret(SecretService secretService, String path, String key) {
        return secretService.readSecret(path, key)
                .blockOptional()
                .orElseThrow(() -> new IllegalStateException(
                        "Missing Vault secret '%s' at path '%s'".formatted(key, path)));
    }
}
