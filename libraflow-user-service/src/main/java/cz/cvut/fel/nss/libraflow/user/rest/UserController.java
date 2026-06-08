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
 * REST API for user management.
 *
 * <p>Endpoints:</p>
 * <ul>
 *   <li>POST /api/v1/users/register - UC-05 registration (public)</li>
 *   <li>GET /api/v1/users/{id} - user detail</li>
 *   <li>GET /api/v1/users/by-username/{username} - lookup for the Auth Server</li>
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
     * UC-05: register a new user. Public endpoint - no JWT required.
     *
     * @param dto validated registration request
     * @return 201 Created with the created UserDto + Location header
     */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<UserDto> register(@Valid @RequestBody UserRegistrationDto dto) {
        UserDto user = userService.register(dto);
        return ResponseEntity
                .created(URI.create("/api/v1/users/" + user.getId()))
                .body(user);
    }

    /** Returns a user by id. */
    @GetMapping("/{id}")
    public UserDto getById(@PathVariable Long id) {
        return userService.findById(id);
    }

    /** Lookup by username - used by the Auth Server during login. */
    @GetMapping("/by-username/{username}")
    public UserDto getByUsername(@PathVariable String username) {
        return userService.findByUsername(username);
    }

    /**
     * INTERNAL endpoint for the Auth Server - returns the password hash.
     *
     * <p><b>Security:</b> this endpoint exposes the password hash needed to verify
     * credentials at login. In production it should be protected via mTLS / an
     * internal API key / network isolation (e.g. a Kubernetes NetworkPolicy). For
     * the semester project it is only documented and assumed to run on a trusted network.</p>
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
     * Internal DTO - carries the password hash. Must not live in common (no service
     * other than the Auth Server should see it).
     */
    public record AuthUserDetail(
            Long id,
            String username,
            String passwordHash,
            String role) {}
}