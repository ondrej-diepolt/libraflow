package cz.cvut.fel.nss.libraflow.auth.service;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * Vystavuje JWT tokeny pro autentizované uživatele.
 *
 * <p>Struktura tokenu:</p>
 * <ul>
 *   <li>Header: alg=RS256, kid=&lt;key id&gt;</li>
 *   <li>Payload (claims):
 *     <ul>
 *       <li>iss – issuer (libraflow-auth-server)</li>
 *       <li>sub – subject (username)</li>
 *       <li>aud – audience (libraflow)</li>
 *       <li>jti – unique JWT ID</li>
 *       <li>iat – issued at</li>
 *       <li>exp – expiration</li>
 *       <li>userId – custom claim (interní ID v DB)</li>
 *       <li>username – custom claim</li>
 *       <li>roles – custom claim (List&lt;String&gt;)</li>
 *     </ul>
 *   </li>
 *   <li>Signature: RS256 podpis privátním klíčem AuthServeru</li>
 * </ul>
 */
@Service
public class JwtTokenService {

    private static final Logger log = LoggerFactory.getLogger(JwtTokenService.class);

    private final JwtKeyHolder keyHolder;
    private final String issuer;
    private final long ttlMinutes;

    public JwtTokenService(JwtKeyHolder keyHolder,
                           @Value("${libraflow.jwt.issuer:libraflow-auth-server}") String issuer,
                           @Value("${libraflow.jwt.ttl-minutes:60}") long ttlMinutes) {
        this.keyHolder = keyHolder;
        this.issuer = issuer;
        this.ttlMinutes = ttlMinutes;
    }

    /**
     * Vystaví JWT pro daného uživatele.
     *
     * @param userId   interní ID v DB
     * @param username uživatelské jméno
     * @param role     role (např. ROLE_MEMBER, ROLE_ADMIN)
     * @return podepsaný JWT + informace o expiration
     */
    public IssuedToken issue(Long userId, String username, String role) {
        Instant now = Instant.now();
        Instant exp = now.plus(ttlMinutes, ChronoUnit.MINUTES);

        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(issuer)
                .subject(username)
                .audience("libraflow")
                .jwtID(UUID.randomUUID().toString())
                .issueTime(Date.from(now))
                .expirationTime(Date.from(exp))
                .claim("userId", userId)
                .claim("username", username)
                .claim("roles", List.of(role))
                .build();

        JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.RS256)
                .keyID(keyHolder.getRsaKey().getKeyID())
                .build();

        SignedJWT signed = new SignedJWT(header, claims);
        try {
            signed.sign(new RSASSASigner(keyHolder.getRsaKey()));
        } catch (JOSEException e) {
            log.error("Failed to sign JWT", e);
            throw new IllegalStateException("Failed to sign JWT", e);
        }

        log.debug("Issued JWT for userId={} username={} role={} exp={}",
                userId, username, role, exp);

        return new IssuedToken(signed.serialize(), ttlMinutes * 60);
    }

    /**
     * Result wrapper – obsahuje JWT string a expiration v sekundách.
     */
    public record IssuedToken(String token, long expiresInSeconds) {}
}