package cz.cvut.fel.nss.libraflow.user.rest;

import cz.cvut.fel.nss.libraflow.common.dto.UserDto;
import cz.cvut.fel.nss.libraflow.common.dto.UserRegistrationDto;
import cz.cvut.fel.nss.libraflow.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/**
 * REST API pro správu uživatelů.
 *
 * <p>Endpointy:</p>
 * <ul>
 *   <li>POST /api/v1/users/register – UC-05 registrace (veřejné)</li>
 *   <li>GET /api/v1/users/{id} – detail uživatele</li>
 *   <li>GET /api/v1/users/by-username/{username} – lookup pro Auth Server</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * UC-05: Registrace nového uživatele. Veřejný endpoint – bez JWT.
     *
     * @param dto validovaný registrační požadavek
     * @return 201 Created s vytvořeným UserDto + Location header
     */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<UserDto> register(@Valid @RequestBody UserRegistrationDto dto) {
        UserDto user = userService.register(dto);
        return ResponseEntity
                .created(URI.create("/api/v1/users/" + user.getId()))
                .body(user);
    }

    /**
     * Detail uživatele dle ID.
     */
    @GetMapping("/{id}")
    public UserDto getById(@PathVariable Long id) {
        return userService.findById(id);
    }

    /**
     * Lookup dle username – použije Auth Server při loginu.
     */
    @GetMapping("/by-username/{username}")
    public UserDto getByUsername(@PathVariable String username) {
        return userService.findByUsername(username);
    }

    /**
     * INTERNAL endpoint pro Auth Server – obsahuje password hash.
     *
     * <p><b>Bezpečnost:</b> Tento endpoint vrací password hash, který je potřeba
     * pro ověření credentials při loginu. V produkci by měl být chráněn
     * mTLS / internal API key / síťovou izolací (NetworkPolicy v Kubernetes).
     * Pro semestrální projekt jen komentář a předpoklad že Auth Server
     * běží na trusted síti.</p>
     */
    @GetMapping("/by-username/{username}/auth-detail")
    public AuthUserDetail getAuthDetail(@PathVariable String username) {
        var user = userService.findUserEntityByUsername(username);
        return new AuthUserDetail(
                user.getId(),
                user.getUsername(),
                user.getPassword(),
                user.getRole().name()
        );
    }

    /**
     * Internal DTO – vrací password hash. Nesmí být v common (žádná jiná
     * služba kromě Auth Serveru ho neuvidí).
     */
    public record AuthUserDetail(
            Long id,
            String username,
            String passwordHash,
            String role) {}
}