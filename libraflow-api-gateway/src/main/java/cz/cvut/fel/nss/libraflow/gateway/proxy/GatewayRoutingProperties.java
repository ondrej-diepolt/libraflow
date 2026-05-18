package cz.cvut.fel.nss.libraflow.gateway.proxy;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Konfigurační properties pro routovací pravidla Gateway.
 *
 * <p>Routy jako list objektů (ne Map) – Spring ConfigurationProperties má
 * problém s klíči obsahujícími lomítka, protože je interpretuje jako
 * nested properties.</p>
 *
 * <p>Příklad konfigurace v application.yml:</p>
 * <pre>
 * libraflow:
 *   gateway:
 *     routes:
 *       - prefix: /api/v1/auth
 *         target: http://localhost:9000
 *       - prefix: /api/v1/users
 *         target: http://localhost:8081
 * </pre>
 */
@ConfigurationProperties(prefix = "libraflow.gateway")
public class GatewayRoutingProperties {

    private List<Route> routes = new ArrayList<>();

    public List<Route> getRoutes() { return routes; }
    public void setRoutes(List<Route> routes) { this.routes = routes; }

    /**
     * Jednotlivá routovací pravidla: URL prefix → backend URL.
     */
    public static class Route {
        private String prefix;
        private String target;

        public String getPrefix() { return prefix; }
        public void setPrefix(String prefix) { this.prefix = prefix; }

        public String getTarget() { return target; }
        public void setTarget(String target) { this.target = target; }
    }
}