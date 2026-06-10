package cz.cvut.fel.nss.libraflow.gateway.config;

import cz.cvut.fel.nss.libraflow.gateway.proxy.GatewayRoutingProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * Configuration for the Reverse Proxy:
 * <ul>
 *   <li>Enables GatewayRoutingProperties (read from application.yml)</li>
 *   <li>Provides a RestClient bean for forwarding requests to the backend</li>
 * </ul>
 */
@Configuration
@EnableConfigurationProperties(GatewayRoutingProperties.class)
public class RoutingConfig {

    /**
     * RestClient used to forward requests to the backend services.
     * <p>No baseUrl - the full URL is assembled by ReverseProxyController.</p>
     */
    @Bean
    public RestClient proxyRestClient() {
        return RestClient.builder().build();
    }
}