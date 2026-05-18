package cz.cvut.fel.nss.libraflow.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * AuthServer – identity provider pro LibraFlow.
 *
 * <p>Vystavuje JWT tokeny (RS256) pro autentizované uživatele.
 * Privátní klíč drží AuthServer, veřejný klíč publikuje přes /oauth2/jwks
 * endpoint, aby resource servery (Catalog, Order) mohly validovat JWT.</p>
 *
 * <p>Credentials validuje přes REST volání na UserService.</p>
 *
 * <p>ComponentScan zahrnuje libraflow-common pro aktivaci sdíleného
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