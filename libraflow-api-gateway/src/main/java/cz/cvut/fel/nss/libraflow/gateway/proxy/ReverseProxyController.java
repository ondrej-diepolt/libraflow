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
 * Reverse Proxy – forwarduje všechny /api/** requesty na backend služby.
 *
 * <p>Logika:</p>
 * <ol>
 *   <li>Zjistí URI requestu (např. /api/v1/users/register)</li>
 *   <li>V routing tabulce najde nejlepší (nejdelší) prefix match</li>
 *   <li>Pokud je request autentizovaný (má JWT), extrahuje claims
 *       a přidá je jako X-User-Id / X-Username / X-User-Roles headers</li>
 *   <li>Forwardne request s upravenými headers</li>
 *   <li>Vrátí response klientovi 1:1</li>
 * </ol>
 *
 * <p><b>Zero-trust pattern:</b> Backend služby nevalidují JWT samy.
 * Gateway už to udělala – backend pouze čte X-User-Id z headerů a věří jim.
 * V Docker / k8s prostředí backend porty nejsou veřejně exponované,
 * takže nikdo nemůže obejít Gateway.</p>
 */
@RestController
public class ReverseProxyController {

    private static final Logger log = LoggerFactory.getLogger(ReverseProxyController.class);

    // Custom headers pro propagaci user kontextu na backend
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

            // Propagacia Content-Type pokud je v requestu
            String contentType = request.getHeader(HttpHeaders.CONTENT_TYPE);
            if (contentType != null) {
                spec.contentType(MediaType.parseMediaType(contentType));
            }

            // Forward Authorization header na backend (backend validuje JWT samostatne)
            String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
            if (authHeader != null) {
                spec.header(HttpHeaders.AUTHORIZATION, authHeader);
            }

            // Propagace user kontextu z JWT (pokud autentizovaný)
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
     * Pokud je request autentizovaný (má validní JWT v SecurityContext),
     * extrahuje claims a přidá je jako headers.
     *
     * <p>Headers které backend dostane:</p>
     * <ul>
     *   <li>X-User-Id: 1</li>
     *   <li>X-Username: admin</li>
     *   <li>X-User-Roles: ROLE_ADMIN,ROLE_MEMBER (comma-separated)</li>
     * </ul>
     *
     * <p>Pro public endpointy (registrace, browse katalogu) Authentication
     * je null, žádné headers se nepropagují.</p>
     */
    private void addUserContextHeaders(RestClient.RequestBodySpec spec) {
        Object authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof JwtAuthenticationToken jwtAuth)) {
            return; // unauthenticated request (e.g. public endpoint)
        }

        Jwt jwt = jwtAuth.getToken();

        // userId claim (Long v JWT, ale string v headeru)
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