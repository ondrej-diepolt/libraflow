package cz.cvut.fel.nss.libraflow.auth.rest;

import cz.cvut.fel.nss.libraflow.auth.service.JwtKeyHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Standardní /oauth2/jwks endpoint – publikuje veřejné klíče pro resource servery.
 *
 * <p>Resource servery (Catalog, Order, User až dostane chráněné endpointy)
 * si stáhnou JWK Set z tohoto endpointu a použijí ho pro validaci JWT podpisu.</p>
 *
 * <p>Spring Boot dokonce má vestavěnou auto-konfiguraci, která tento endpoint
 * dokáže parsovat – stačí v resource serveru nastavit:</p>
 * <pre>
 * spring.security.oauth2.resourceserver.jwt.jwk-set-uri: http://localhost:9000/oauth2/jwks
 * </pre>
 *
 * <p>Příklad odpovědi:</p>
 * <pre>
 * {
 *   "keys": [
 *     {
 *       "kty": "RSA",
 *       "kid": "uuid-abc",
 *       "alg": "RS256",
 *       "use": "sig",
 *       "n": "<modulus>",
 *       "e": "AQAB"
 *     }
 *   ]
 * }
 * </pre>
 */
@RestController
public class JwksController {

    private final JwtKeyHolder keyHolder;

    public JwksController(JwtKeyHolder keyHolder) {
        this.keyHolder = keyHolder;
    }

    @GetMapping(path = "/oauth2/jwks", produces = "application/json")
    public Map<String, Object> jwks() {
        return keyHolder.getPublicJwkSet().toJSONObject();
    }
}