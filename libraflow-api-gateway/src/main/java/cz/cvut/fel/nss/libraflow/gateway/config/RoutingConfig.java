package cz.cvut.fel.nss.libraflow.gateway.config;

import cz.cvut.fel.nss.libraflow.gateway.proxy.GatewayRoutingProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * Konfigurace pro Reverse Proxy:
 * <ul>
 *   <li>Aktivuje GatewayRoutingProperties (čte z application.yml)</li>
 *   <li>Poskytuje RestClient bean pro forward requestů na backend</li>
 * </ul>
 */
@Configuration
@EnableConfigurationProperties(GatewayRoutingProperties.class)
public class RoutingConfig {

    /**
     * RestClient pro forwardování requestů na backend služby.
     * <p>Bez baseUrl – plnou URL si poskládá ReverseProxyController.</p>
     */
    @Bean
    public RestClient proxyRestClient() {
        return RestClient.builder().build();
    }
}