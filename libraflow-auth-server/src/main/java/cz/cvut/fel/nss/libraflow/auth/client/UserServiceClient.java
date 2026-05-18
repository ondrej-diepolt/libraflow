package cz.cvut.fel.nss.libraflow.auth.client;

import cz.cvut.fel.nss.libraflow.common.exception.UnauthorizedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;

/**
 * REST klient pro UserService.
 *
 * <p>Volá internal endpoint UserService pro získání user lookup s password hashem
 * (potřebné pro ověření credentials při loginu).</p>
 *
 * <p><b>Resilience pattern:</b> Circuit Breaker (Resilience4j) – pokud UserService
 * začne padat (50 % requestů selže v okně 10 requestů), Circuit Breaker se otevře
 * a další volání rovnou skončí ve fallback metodě bez čekání na network timeout.</p>
 */
@Component
public class UserServiceClient {

    private static final Logger log = LoggerFactory.getLogger(UserServiceClient.class);
    private static final String CB_NAME = "userService";

    private final RestClient restClient;

    public UserServiceClient(@Value("${libraflow.user-service.url}") String userServiceUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(userServiceUrl)
                .build();
    }

    /**
     * Lookup uživatele dle username s password hashem.
     *
     * <p>Pozn.: tento endpoint UserService vrací password hash – proto by
     * v produkci měl být chráněný (mTLS, internal API key, nebo síťová izolace).
     * Pro semestrální projekt necháme otevřený, ale komentář v UserController
     * to označuje jako INTERNAL.</p>
     *
     * @param username uživatelské jméno
     * @return AuthUserDetail s id, username, passwordHash, role
     * @throws UnauthorizedException pokud user neexistuje (404) – vrací se jako 401 klientovi
     */
    @CircuitBreaker(name = CB_NAME, fallbackMethod = "lookupFallback")
    public AuthUserDetail lookup(String username) {
        try {
            return restClient.get()
                    .uri("/api/v1/users/by-username/{u}/auth-detail", username)
                    .retrieve()
                    .body(AuthUserDetail.class);
        } catch (HttpStatusCodeException e) {
            log.warn("UserService lookup failed for username={} status={}",
                    username, e.getStatusCode());
            // Don't leak whether user exists - vrátíme generic 401
            throw new UnauthorizedException("Invalid credentials");
        }
    }

    /**
     * Fallback metoda – volá se když Circuit Breaker je OPEN nebo když vznikne
     * neočekávaná chyba mimo HttpStatusCodeException.
     *
     * <p>Signature MUSÍ odpovídat original metodě + Throwable na konci.</p>
     */
    @SuppressWarnings("unused")
    private AuthUserDetail lookupFallback(String username, Throwable ex) {
        log.error("Circuit breaker fallback for username={} (ex={})",
                username, ex.getClass().getSimpleName());
        throw new UnauthorizedException("Authentication service temporarily unavailable");
    }

    /**
     * Internal DTO mirroring UserService /auth-detail endpoint response.
     *
     * <p>Není v common, protože je čistě interní mezi UserService a AuthServer.</p>
     */
    public record AuthUserDetail(
            Long id,
            String username,
            String passwordHash,
            String role) {}
}