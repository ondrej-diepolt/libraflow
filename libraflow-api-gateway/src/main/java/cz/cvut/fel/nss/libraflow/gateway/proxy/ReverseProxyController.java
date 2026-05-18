package cz.cvut.fel.nss.libraflow.gateway.proxy;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;

/**
 * Reverse Proxy – forwarduje všechny /api/** requesty na backend služby.
 *
 * <p>Logika:</p>
 * <ol>
 *   <li>Zjistí URI requestu (např. /api/v1/users/register)</li>
 *   <li>V routing tabulce najde nejlepší (nejdelší) prefix match</li>
 *   <li>Sestaví backend URL a forwardne request</li>
 *   <li>Vrátí response klientovi 1:1</li>
 * </ol>
 */
@RestController
public class ReverseProxyController {

    private static final Logger log = LoggerFactory.getLogger(ReverseProxyController.class);

    private final RestClient restClient;
    private final GatewayRoutingProperties routing;

    public ReverseProxyController(RestClient proxyRestClient,
                                  GatewayRoutingProperties routing) {
        this.restClient = proxyRestClient;
        this.routing = routing;
        log.info("Gateway initialized with {} routes:", routing.getRoutes().size());
        routing.getRoutes().forEach(r ->
                log.info("  {} -> {}", r.getPrefix(), r.getTarget()));
    }

    @RequestMapping("/api/**")
    public ResponseEntity<String> proxy(HttpServletRequest request,
                                        @RequestBody(required = false) String body) {
        String path = request.getRequestURI();
        String query = request.getQueryString();
        HttpMethod method = HttpMethod.valueOf(request.getMethod());

        String backendBaseUrl = findBackend(path);
        if (backendBaseUrl == null) {
            log.warn("No route configured for path={}", path);
            return ResponseEntity.notFound().build();
        }

        String targetUrl = backendBaseUrl + path + (query != null ? "?" + query : "");
        log.debug("Forwarding {} {} -> {}", method, path, targetUrl);

        try {
            RestClient.RequestBodySpec spec = restClient.method(method).uri(targetUrl);

            String contentType = request.getHeader(HttpHeaders.CONTENT_TYPE);
            if (contentType != null) {
                spec.contentType(MediaType.parseMediaType(contentType));
            }

            ResponseEntity<String> response = (body != null && !body.isEmpty())
                    ? spec.body(body).retrieve().toEntity(String.class)
                    : spec.retrieve().toEntity(String.class);

            return response;
        } catch (HttpStatusCodeException e) {
            log.debug("Backend returned status={} for path={}", e.getStatusCode(), path);
            return ResponseEntity
                    .status(e.getStatusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(e.getResponseBodyAsString());
        } catch (Exception e) {
            log.error("Proxy forward failed for path={}", path, e);
            return ResponseEntity
                    .status(502)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("{\"error\":\"Bad Gateway\",\"message\":\"Backend service unavailable\"}");
        }
    }

    /**
     * Najde nejdelší matching prefix v routing tabulce.
     */
    private String findBackend(String path) {
        String bestMatch = null;
        int bestLength = -1;
        for (GatewayRoutingProperties.Route route : routing.getRoutes()) {
            String prefix = route.getPrefix();
            if (path.startsWith(prefix) && prefix.length() > bestLength) {
                bestMatch = route.getTarget();
                bestLength = prefix.length();
            }
        }
        return bestMatch;
    }
}