package cz.cvut.fel.nss.libraflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * API Gateway – jediný vstupní bod do systému LibraFlow.
 *
 * <p>Zodpovědnosti:</p>
 * <ul>
 *   <li>Validace JWT tokenů (přes JWKS z Auth Serveru)</li>
 *   <li>Reverse proxy: routování requestů na backend mikroslužby</li>
 *   <li>Propagace user kontextu jako X-User-Id / X-User-Roles headers</li>
 * </ul>
 *
 * <p>Třída si zachovává původní název LibraflowApplication a balíček
 * cz.cvut.fel.nss.libraflow (kořen) z historických důvodů – byla
 * vstupním bodem monolitické aplikace před dekompozicí.</p>
 *
 * <p>ComponentScan zahrnuje balíček 'gateway' (logika Gateway) a 'common'
 * (sdílené GlobalExceptionHandler).</p>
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