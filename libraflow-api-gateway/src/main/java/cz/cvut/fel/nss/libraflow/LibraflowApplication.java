package cz.cvut.fel.nss.libraflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * API Gateway - the single entry point into the LibraFlow system.
 *
 * <p>Responsibilities:</p>
 * <ul>
 *   <li>JWT token validation (via JWKS from the Auth Server)</li>
 *   <li>Reverse proxy: routing requests to the backend microservices</li>
 *   <li>Propagating the user context as X-User-Id / X-User-Roles headers</li>
 * </ul>
 *
 * <p>The class keeps its original name LibraflowApplication and the root package
 * cz.cvut.fel.nss.libraflow for historical reasons - it was the entry point of the
 * monolithic application before the decomposition.</p>
 *
 * <p>The ComponentScan includes the 'gateway' package (gateway logic) and 'common'
 * (the shared GlobalExceptionHandler).</p>
 */
@SpringBootApplication
@ComponentScan(basePackages = {
        "cz.cvut.fel.nss.libraflow",
        "cz.cvut.fel.nss.libraflow.gateway",
        "cz.cvut.fel.nss.libraflow.common"
})
public class LibraflowApplication {

    public static void main(String[] args) {
        SpringApplication.run(LibraflowApplication.class, args);
    }
}