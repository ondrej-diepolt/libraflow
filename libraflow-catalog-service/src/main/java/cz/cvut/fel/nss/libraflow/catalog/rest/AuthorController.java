package cz.cvut.fel.nss.libraflow.catalog.rest;

import cz.cvut.fel.nss.libraflow.catalog.service.AuthorService;
import cz.cvut.fel.nss.libraflow.common.dto.AuthorDto;
import cz.cvut.fel.nss.libraflow.common.exception.ForbiddenException;
import cz.cvut.fel.nss.libraflow.common.security.JwtClaimsUtils;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * REST controller for managing Author resources.
 * Exposes endpoints at /api/v1/authors.
 * Read operations are public, while write/delete operations require Admin privileges.
 */
@RestController
@RequestMapping("/api/v1/authors")
public class AuthorController {

    private final AuthorService authorService;

    public AuthorController(AuthorService authorService) {
        this.authorService = authorService;
    }

    /**
     * Retrieves all authors.
     * Accessible by anyone.
     */
    @GetMapping
    public List<AuthorDto> findAll() { return authorService.findAll(); }

    /**
     * Retrieves a specific author by their ID.
     * Accessible by anyone.
     */
    @GetMapping("/{id}")
    public AuthorDto findById(@PathVariable Long id) { return authorService.findById(id); }

    /**
     * Creates a new author.
     * Requires Admin role.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<AuthorDto> create(@Valid @RequestBody AuthorDto dto) {
        requireAdmin();
        AuthorDto author = authorService.create(dto);
        return ResponseEntity
                .created(URI.create("/api/v1/authors/" + author.getId()))
                .body(author);
    }

    /**
     * Deletes an author by their ID.
     * Requires Admin role.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        requireAdmin();
        authorService.deleteById(id);
    }

    /**
     * Helper method to enforce Admin authorization.
     */
    private void requireAdmin() {
        if (!JwtClaimsUtils.isAdmin()) throw new ForbiddenException("Admin role required");
    }
}