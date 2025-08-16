package com.gradlemedium206.paymentgateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.vault.authentication.AppRoleAuthentication;
import org.springframework.vault.authentication.AppRoleAuthenticationOptions;
import org.springframework.vault.authentication.ClientAuthentication;
import org.springframework.vault.client.VaultEndpoint;
import org.springframework.vault.config.AbstractVaultConfiguration;
import org.springframework.vault.core.VaultTemplate;

import java.net.URI;
import java.net.URISyntaxException;

/**
 * Configuration class for Spring Vault integration providing secure credential management for payment providers.
 * 
 * This class configures the connection to HashiCorp Vault which is used to securely store and retrieve
 * payment provider credentials. Using Vault ensures that sensitive information like API keys and secrets
 * are not stored directly in application code or configuration files.
 */
@Configuration
public class VaultConfig {

    /**
     * URI of the Vault server
     */
    @Value("${vault.uri}")
    private String vaultUri;

    /**
     * Vault namespace for multi-tenant isolation
     */
    @Value("${vault.namespace}")
    private String namespace;

    /**
     * AppRole role ID for Vault authentication
     */
    @Value("${vault.approle.role-id}")
    private String roleId;

    /**
     * AppRole secret ID for Vault authentication
     */
    @Value("${vault.approle.secret-id}")
    private String secretId;

    /**
     * Creates a configured VaultTemplate instance for interacting with the Vault server.
     * 
     * The template is configured with AppRole authentication which is recommended for 
     * service-to-service authentication in production environments.
     *
     * @return The configured VaultTemplate instance
     * @throws URISyntaxException if the vault URI is invalid
     */
    @Bean
    public VaultTemplate vaultTemplate() throws URISyntaxException {
        // Create Vault endpoint from URI
        VaultEndpoint vaultEndpoint = VaultEndpoint.from(new URI(vaultUri));
        
        // Configure AppRole authentication
        AppRoleAuthenticationOptions options = AppRoleAuthenticationOptions.builder()
                .roleId(AppRoleAuthenticationOptions.RoleId.provided(roleId))
                .secretId(AppRoleAuthenticationOptions.SecretId.provided(secretId))
                .build();
        
        // Create RestOperations for Vault endpoint
        org.springframework.web.client.RestTemplate restOperations = new org.springframework.web.client.RestTemplate();
        
        // Create authentication
        ClientAuthentication authentication = new AppRoleAuthentication(options, restOperations);
        
        // Create and configure VaultTemplate with namespace support
        VaultTemplate template = new VaultTemplate(vaultEndpoint, authentication);
        
        // FIXME: Implement proper error handling for authentication failures
        
        // TODO: Add support for Vault token renewal to prevent token expiration issues
        
        // TODO: Implement health check for Vault connection at startup
        
        return template;
    }
}