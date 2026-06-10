package cz.cvut.fel.nss.libraflow.gateway.proxy;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Configuration properties for the Gateway routing rules.
 *
 * <p>Routes are a list of objects (not a Map) - Spring ConfigurationProperties has
 * trouble with keys containing slashes, because it interprets them as nested
 * properties.</p>
 *
 * <p>Example configuration in application.yml:</p>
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
     * A single routing rule: URL prefix -> backend URL.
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