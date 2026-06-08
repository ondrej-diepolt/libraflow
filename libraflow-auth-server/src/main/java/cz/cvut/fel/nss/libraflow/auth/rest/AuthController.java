package cz.cvut.fel.nss.libraflow.auth.rest;

import cz.cvut.fel.nss.libraflow.auth.client.UserServiceClient;
import cz.cvut.fel.nss.libraflow.auth.service.JwtTokenService;
import cz.cvut.fel.nss.libraflow.common.dto.JwtTokenDto;
import cz.cvut.fel.nss.libraflow.common.dto.LoginRequestDto;
import cz.cvut.fel.nss.libraflow.common.exception.UnauthorizedException;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST API for user authentication.
 *
 * <p>Endpoints:</p>
 * <ul>
 *   <li>POST /api/v1/auth/login - issues a JWT after successful credential verification</li>
 * </ul>
 *
 * <p>Login flow:</p>
 * <ol>
 *   <li>Client sends username + password (plain text over HTTPS)</li>
 *   <li>Auth Server calls user service /auth-detail -> gets the password hash + roles</li>
 *   <li>BCrypt.matches() verifies the password against the hash</li>
 *   <li>If OK, JwtTokenService issues a signed JWT</li>
 *   <li>Client uses the JWT on subsequent requests (Authorization: Bearer ...)</li>
 * </ol>
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final UserServiceClient userServiceClient;
    private final JwtTokenService tokenService;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserServiceClient userServiceClient,
                          JwtTokenService tokenService,
                          PasswordEncoder passwordEncoder) {
        this.userServiceClient = userServiceClient;
        this.tokenService = tokenService;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Accepts username/password and, if they match, returns a JWT.
     *
     * @param request validated login request
     * @return JwtTokenDto with the access token and its expiration
     * @throws UnauthorizedException if the user does not exist or the password is wrong
     */
    @PostMapping("/login")
    public JwtTokenDto login(@Valid @RequestBody LoginRequestDto request) {
        log.debug("Login attempt for username={}", request.getUsername());

        // 1. Look up the user in the user service (via the Circuit Breaker)
        UserServiceClient.AuthUserDetail user = userServiceClient.lookup(request.getUsername());

        // 2. Verify the password against the BCrypt hash
        if (!passwordEncoder.matches(request.getPassword(), user.passwordHash())) {
            log.warn("Login failed: bad password for username={}", request.getUsername());
            throw new UnauthorizedException("Invalid credentials");
        }

        // 3. Issue the JWT
        JwtTokenService.IssuedToken issued = tokenService.issue(
                user.id(), user.username(), user.role()
        );

        log.info("Issued JWT for userId={} username={} role={}",
                user.id(), user.username(), user.role());

        return new JwtTokenDto(issued.token(), issued.expiresInSeconds());
    }
}