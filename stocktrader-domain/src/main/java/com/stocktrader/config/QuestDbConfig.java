package com.stocktrader.config;

import com.stocktrader.domain.questdb.QuestDbSenderFactory;
import com.stocktrader.domain.vault.SecretService;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class QuestDbConfig {

    private static final String PGWIRE_DATABASE_NAME = "qdb";

    @Bean
    public DataSource questDbDataSource(SecretService secretService,
                                         @Value("${vault.database.secret-path}") String secretPath) {
        String host = secretService.readRequired(secretPath, "questdb.host");
        String port = secretService.readRequired(secretPath, "questdb.pg_port");
        String username = secretService.readRequired(secretPath, "questdb.username");
        String password = secretService.readRequired(secretPath, "questdb.password");

        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl("jdbc:postgresql://%s:%s/%s".formatted(host, port, PGWIRE_DATABASE_NAME));
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        return dataSource;
    }

    @Bean
    public QuestDbSenderFactory questDbSenderFactory(SecretService secretService,
                                                       @Value("${vault.database.secret-path}") String secretPath) {
        String host = secretService.readRequired(secretPath, "questdb.host");
        String port = secretService.readRequired(secretPath, "questdb.http_port");
        String username = secretService.readRequired(secretPath, "questdb.username");
        String password = secretService.readRequired(secretPath, "questdb.password");

        String confString = "http::addr=%s:%s;username=%s;password=%s;".formatted(host, port, username, password);
        return new QuestDbSenderFactory(confString);
    }
}
