package cz.cvut.fel.nss.libraflow.auth.rest;

import cz.cvut.fel.nss.libraflow.auth.service.JwtKeyHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Standard /oauth2/jwks endpoint - publishes the public keys for resource servers.
 *
 * <p>Resource servers (Catalog, Order, and User once it gets protected endpoints)
 * fetch the JWK Set from this endpoint and use it to validate the JWT signature.</p>
 *
 * <p>Spring Boot even has built-in auto-configuration that can parse this endpoint -
 * in the resource server it is enough to set:</p>
 * <pre>
 * spring.security.oauth2.resourceserver.jwt.jwk-set-uri: http://localhost:9000/oauth2/jwks
 * </pre>
 *
 * <p>Example response:</p>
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