package com.stocktrader.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.vault.authentication.AppRoleAuthentication;
import org.springframework.vault.authentication.AppRoleAuthenticationOptions;
import org.springframework.vault.authentication.AppRoleAuthenticationOptions.RoleId;
import org.springframework.vault.authentication.AppRoleAuthenticationOptions.SecretId;
import org.springframework.vault.authentication.ClientAuthentication;
import org.springframework.vault.client.ClientHttpRequestFactoryFactory;
import org.springframework.vault.client.VaultClients;
import org.springframework.vault.client.VaultEndpoint;
import org.springframework.vault.core.VaultTemplate;
import org.springframework.vault.support.ClientOptions;
import org.springframework.vault.support.SslConfiguration;
import org.springframework.web.client.RestOperations;

import java.net.URI;

@Configuration
public class VaultConfig {

    @Bean
    public VaultTemplate vaultTemplate(@Value("${vault.uri}") String uri,
                                        @Value("${vault.app-role.role-id}") String roleId,
                                        @Value("${vault.app-role.secret-id}") String secretId) {
        VaultEndpoint endpoint = VaultEndpoint.from(URI.create(uri));

        AppRoleAuthenticationOptions options = AppRoleAuthenticationOptions.builder()
                .roleId(RoleId.provided(roleId))
                .secretId(SecretId.provided(secretId))
                .build();

        ClientHttpRequestFactory requestFactory =
                ClientHttpRequestFactoryFactory.create(new ClientOptions(), SslConfiguration.unconfigured());
        RestOperations restOperations = VaultClients.createRestTemplate(endpoint, requestFactory);

        ClientAuthentication authentication = new AppRoleAuthentication(options, restOperations);
        return new VaultTemplate(endpoint, authentication);
    }
}
