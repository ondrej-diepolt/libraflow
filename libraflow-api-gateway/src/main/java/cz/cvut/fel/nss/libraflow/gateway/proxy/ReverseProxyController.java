package cz.cvut.fel.nss.libraflow.gateway.proxy;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;

import java.util.Collection;
import java.util.stream.Collectors;

/**
 * Reverse Proxy - forwards all /api/** requests to the backend services.
 *
 * <p>Flow:</p>
 * <ol>
 *   <li>Determine the request URI (e.g. /api/v1/users/register)</li>
 *   <li>Find the best (longest) prefix match in the routing table</li>
 *   <li>If the request is authenticated (has a JWT), extract the claims
 *       and add them as X-User-Id / X-Username / X-User-Roles headers</li>
 *   <li>Forward the request with the adjusted headers</li>
 *   <li>Return the response to the client 1:1</li>
 * </ol>
 *
 * <p><b>Zero-trust pattern:</b> the backend services do not validate the JWT themselves.
 * The Gateway has already done it - the backend only reads X-User-Id from the headers and
 * trusts them. In a Docker / k8s environment the backend ports are not publicly exposed,
 * so nobody can bypass the Gateway.</p>
 */
@RestController
public class ReverseProxyController {

    private static final Logger log = LoggerFactory.getLogger(ReverseProxyController.class);

    // Custom headers for propagating the user context to the backend
    private static final String HEADER_USER_ID = "X-User-Id";
    private static final String HEADER_USERNAME = "X-Username";
    private static final String HEADER_USER_ROLES = "X-User-Roles";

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

            // Propagate Content-Type if present on the request
            String contentType = request.getHeader(HttpHeaders.CONTENT_TYPE);
            if (contentType != null) {
                spec.contentType(MediaType.parseMediaType(contentType));
            }

            // Forward the Authorization header to the backend (the backend validates the JWT on its own)
            String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
            if (authHeader != null) {
                spec.header(HttpHeaders.AUTHORIZATION, authHeader);
            }

            // Propagate the user context from the JWT (if authenticated)
            addUserContextHeaders(spec);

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
     * If the request is authenticated (has a valid JWT in the SecurityContext),
     * extracts the claims and adds them as headers.
     *
     * <p>Headers the backend receives:</p>
     * <ul>
     *   <li>X-User-Id: 1</li>
     *   <li>X-Username: admin</li>
     *   <li>X-User-Roles: ROLE_ADMIN,ROLE_MEMBER (comma-separated)</li>
     * </ul>
     *
     * <p>For public endpoints (registration, catalog browsing) the Authentication
     * is null and no headers are propagated.</p>
     */
    private void addUserContextHeaders(RestClient.RequestBodySpec spec) {
        Object authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof JwtAuthenticationToken jwtAuth)) {
            return; // unauthenticated request (e.g. public endpoint)
        }

        Jwt jwt = jwtAuth.getToken();

        // userId claim (Long in the JWT, but a string in the header)
        Object userId = jwt.getClaim("userId");
        if (userId != null) {
            spec.header(HEADER_USER_ID, userId.toString());
        }

        // username claim
        String username = jwt.getClaim("username");
        if (username != null) {
            spec.header(HEADER_USERNAME, username);
        }

        // roles claim (List<String>) - comma-separated
        Collection<String> roles = jwt.getClaim("roles");
        if (roles != null && !roles.isEmpty()) {
            String rolesHeader = roles.stream().collect(Collectors.joining(","));
            spec.header(HEADER_USER_ROLES, rolesHeader);
        }

        log.debug("Propagating user context: userId={} username={} roles={}",
                userId, username, roles);
    }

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