package cz.cvut.fel.nss.libraflow.catalog.rest;

import cz.cvut.fel.nss.libraflow.catalog.service.BookService;
import cz.cvut.fel.nss.libraflow.common.dto.BookCreateDto;
import cz.cvut.fel.nss.libraflow.common.dto.BookDto;
import cz.cvut.fel.nss.libraflow.common.dto.PageResponse;
import cz.cvut.fel.nss.libraflow.common.dto.SearchResultDto;
import cz.cvut.fel.nss.libraflow.common.security.JwtClaimsUtils;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * REST API for managing the book catalog.
 * <p>UC-04: Admin CRUD. Public GET endpoints for browsing the catalog.</p>
 */
@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public List<BookDto> findAll() {
        return bookService.findAll();
    }

    @GetMapping("/{id}")
    public BookDto findById(@PathVariable Long id) {
        return bookService.findById(id);
    }

    /**
     * FR-03: Full-text search via Elasticsearch.
     * Results are cached in Hazelcast.
     */
    @GetMapping("/search")
    public PageResponse<SearchResultDto> search(
            @RequestParam(name = "q") String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return bookService.search(q, page, size);
    }

    /**
     * UC-04: Admin - Create a book.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<BookDto> create(@Valid @RequestBody BookCreateDto dto) {
        requireAdmin();
        BookDto book = bookService.create(dto);
        return ResponseEntity
                .created(URI.create("/api/v1/books/" + book.getId()))
                .body(book);
    }

    /**
     * UC-04: Admin - Update a book.
     */
    @PutMapping("/{id}")
    public BookDto update(@PathVariable Long id, @Valid @RequestBody BookCreateDto dto) {
        requireAdmin();
        return bookService.update(id, dto);
    }

    /**
     * UC-04: Admin - Delete a book.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        requireAdmin();
        bookService.delete(id);
    }

    private void requireAdmin() {
        if (!JwtClaimsUtils.isAdmin()) {
            throw new cz.cvut.fel.nss.libraflow.common.exception.ForbiddenException(
                    "Admin role required");
        }
    }
}