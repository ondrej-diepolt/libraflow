package cz.cvut.fel.nss.libraflow.auth.service;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.UUID;

/**
 * RSA klíčový pár pro podpis JWT tokenů.
 *
 * <p>Privátní klíč zůstává v AuthServeru – podepisuje JWT.
 * Veřejný klíč publikujeme přes /oauth2/jwks – resource servery
 * (Catalog, Order) si ho stáhnou a validují podpis JWT.</p>
 *
 * <p><b>Poznámka pro produkci:</b> Pro semestrální projekt generujeme klíče
 * při startupu (in-memory). V produkci by se klíče načítaly z HSM/Vault/keystore
 * aby byly stabilní napříč restarty a rotace byla controlled.</p>
 */
@Component
public class JwtKeyHolder {

    private static final Logger log = LoggerFactory.getLogger(JwtKeyHolder.class);

    private RSAKey rsaKey;

    @PostConstruct
    public void init() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair keyPair = generator.generateKeyPair();

        this.rsaKey = new RSAKey.Builder((RSAPublicKey) keyPair.getPublic())
                .privateKey((RSAPrivateKey) keyPair.getPrivate())
                .keyID(UUID.randomUUID().toString())
                .build();

        log.info("Generated RSA key pair for JWT signing, kid={}", rsaKey.getKeyID());
    }

    /**
     * RSA klíč (s privátní částí) pro podpis JWT.
     */
    public RSAKey getRsaKey() {
        return rsaKey;
    }

    /**
     * Veřejná část klíče v JWK Set formátu (pro publikaci na /oauth2/jwks).
     */
    public JWKSet getPublicJwkSet() {
        return new JWKSet(rsaKey.toPublicJWK());
    }
}