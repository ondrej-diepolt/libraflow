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
 * REST client for the user service.
 *
 * <p>Calls the user service's internal endpoint to obtain a user lookup including
 * the password hash (needed to verify credentials at login).</p>
 *
 * <p><b>Resilience pattern:</b> Circuit Breaker (Resilience4j) - if the user
 * service starts failing (50% of requests fail within a window of 10), the breaker
 * opens and further calls go straight to the fallback without waiting on a network
 * timeout.</p>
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
     * Looks up a user by username, including the password hash.
     *
     * <p>Note: this user-service endpoint returns the password hash, so in production
     * it should be protected (mTLS, internal API key, or network isolation). For the
     * semester project it is left open but marked INTERNAL in the UserController.</p>
     *
     * @param username the username
     * @return AuthUserDetail with id, username, passwordHash, role
     * @throws UnauthorizedException if the user does not exist (404) - returned as 401 to the caller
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
            // Don't leak whether the user exists - return a generic 401
            throw new UnauthorizedException("Invalid credentials");
        }
    }

    /**
     * Fallback method - invoked when the Circuit Breaker is OPEN or when an
     * unexpected error outside HttpStatusCodeException occurs.
     *
     * <p>The signature MUST match the original method plus a trailing Throwable.</p>
     */
    @SuppressWarnings("unused")
    private AuthUserDetail lookupFallback(String username, Throwable ex) {
        log.error("Circuit breaker fallback for username={} (ex={})",
                username, ex.getClass().getSimpleName());
        throw new UnauthorizedException("Authentication service temporarily unavailable");
    }

    /**
     * Internal DTO mirroring the user service /auth-detail endpoint response.
     *
     * <p>Not in common because it is purely internal between the user service and the Auth Server.</p>
     */
    public record AuthUserDetail(
            Long id,
            String username,
            String passwordHash,
            String role) {}
}