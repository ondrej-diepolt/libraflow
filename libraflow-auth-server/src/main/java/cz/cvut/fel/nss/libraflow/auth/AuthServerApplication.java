package cz.cvut.fel.nss.libraflow.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * Auth Server - identity provider for LibraFlow.
 *
 * <p>Issues JWT tokens (RS256) for authenticated users. The Auth Server holds the
 * private key and publishes the public key via the /oauth2/jwks endpoint so that
 * resource servers (Catalog, Order) can validate JWTs.</p>
 *
 * <p>Credentials are validated via a REST call to the user service.</p>
 *
 * <p>The component scan includes libraflow-common to activate the shared
 * GlobalExceptionHandler.</p>
 */
@SpringBootApplication
@ComponentScan(basePackages = {
        "cz.cvut.fel.nss.libraflow.auth",
        "cz.cvut.fel.nss.libraflow.common"
})
public class AuthServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServerApplication.class, args);
    }
}