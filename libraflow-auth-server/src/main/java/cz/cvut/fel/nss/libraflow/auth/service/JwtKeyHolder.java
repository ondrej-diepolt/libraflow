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
 * RSA key pair used to sign JWT tokens.
 *
 * <p>The private key stays in the Auth Server and signs JWTs. The public key is
 * published via /oauth2/jwks - resource servers (Catalog, Order) fetch it and
 * validate the JWT signature.</p>
 *
 * <p><b>Production note:</b> for the semester project the keys are generated at
 * startup (in-memory). In production they would be loaded from an HSM/Vault/keystore
 * so they stay stable across restarts and rotation is controlled.</p>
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

    /** The RSA key (including the private part) used to sign JWTs. */
    public RSAKey getRsaKey() {
        return rsaKey;
    }

    /** The public part of the key in JWK Set format (for publishing on /oauth2/jwks). */
    public JWKSet getPublicJwkSet() {
        return new JWKSet(rsaKey.toPublicJWK());
    }
}