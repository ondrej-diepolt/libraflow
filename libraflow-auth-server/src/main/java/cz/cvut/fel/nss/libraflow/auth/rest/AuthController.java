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
 * REST API pro autentizaci uživatelů.
 *
 * <p>Endpointy:</p>
 * <ul>
 *   <li>POST /api/v1/auth/login – vystaví JWT po úspěšném ověření credentials</li>
 * </ul>
 *
 * <p>Login flow:</p>
 * <ol>
 *   <li>Klient pošle username + password (plain text přes HTTPS)</li>
 *   <li>Auth Server zavolá UserService /auth-detail → dostane password hash + roles</li>
 *   <li>BCrypt.matches() ověří heslo proti hashi</li>
 *   <li>Pokud OK, JwtTokenService vystaví podepsaný JWT</li>
 *   <li>Klient JWT použije v dalších requestech (Authorization: Bearer ...)</li>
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
     * Přijme username/password a pokud souhlasí, vrátí JWT token.
     *
     * @param request validovaný login request
     * @return JwtTokenDto s access_token a expirací
     * @throws UnauthorizedException pokud user neexistuje nebo špatné heslo
     */
    @PostMapping("/login")
    public JwtTokenDto login(@Valid @RequestBody LoginRequestDto request) {
        log.debug("Login attempt for username={}", request.getUsername());

        // 1. Lookup user v UserService (přes Circuit Breaker)
        UserServiceClient.AuthUserDetail user = userServiceClient.lookup(request.getUsername());

        // 2. Ověř heslo proti BCrypt hashi
        if (!passwordEncoder.matches(request.getPassword(), user.passwordHash())) {
            log.warn("Login failed: bad password for username={}", request.getUsername());
            throw new UnauthorizedException("Invalid credentials");
        }

        // 3. Vystaví JWT
        JwtTokenService.IssuedToken issued = tokenService.issue(
                user.id(), user.username(), user.role()
        );

        log.info("Issued JWT for userId={} username={} role={}",
                user.id(), user.username(), user.role());

        return new JwtTokenDto(issued.token(), issued.expiresInSeconds());
    }
}