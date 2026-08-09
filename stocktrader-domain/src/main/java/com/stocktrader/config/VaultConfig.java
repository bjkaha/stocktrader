package com.stocktrader.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ClientHttpConnector;
import org.springframework.vault.authentication.AppRoleAuthentication;
import org.springframework.vault.authentication.AppRoleAuthenticationOptions;
import org.springframework.vault.authentication.AppRoleAuthenticationOptions.RoleId;
import org.springframework.vault.authentication.AppRoleAuthenticationOptions.SecretId;
import org.springframework.vault.authentication.AuthenticationSteps;
import org.springframework.vault.authentication.AuthenticationStepsOperator;
import org.springframework.vault.authentication.VaultTokenSupplier;
import org.springframework.vault.client.ClientHttpConnectorFactory;
import org.springframework.vault.client.VaultEndpoint;
import org.springframework.vault.client.WebClientBuilder;
import org.springframework.vault.core.ReactiveVaultTemplate;
import org.springframework.vault.support.ClientOptions;
import org.springframework.vault.support.SslConfiguration;
import org.springframework.web.reactive.function.client.WebClient;

import java.net.URI;

@Configuration
public class VaultConfig {

    @Bean
    public ReactiveVaultTemplate reactiveVaultTemplate(@Value("${vault.uri}") String uri,
                                                         @Value("${vault.app-role.role-id}") String roleId,
                                                         @Value("${vault.app-role.secret-id}") String secretId) {
        VaultEndpoint endpoint = VaultEndpoint.from(URI.create(uri));

        AppRoleAuthenticationOptions options = AppRoleAuthenticationOptions.builder()
                .roleId(RoleId.provided(roleId))
                .secretId(SecretId.provided(secretId))
                .build();

        ClientHttpConnector httpConnector =
                ClientHttpConnectorFactory.create(new ClientOptions(), SslConfiguration.unconfigured());

        WebClient webClient = WebClientBuilder.builder()
                .endpoint(endpoint)
                .httpConnector(httpConnector)
                .build();

        AuthenticationSteps authenticationSteps = AppRoleAuthentication.createAuthenticationSteps(options);
        VaultTokenSupplier tokenSupplier = new AuthenticationStepsOperator(authenticationSteps, webClient);

        return new ReactiveVaultTemplate(endpoint, httpConnector, tokenSupplier);
    }
}
