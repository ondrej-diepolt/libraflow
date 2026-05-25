package cz.cvut.fel.nss.libraflow.catalog.rest;

import cz.cvut.fel.nss.libraflow.catalog.cache.CacheConfig;
import cz.cvut.fel.nss.libraflow.catalog.search.BookSearchDocument;
import cz.cvut.fel.nss.libraflow.catalog.search.BookSearchRepository;
import cz.cvut.fel.nss.libraflow.catalog.service.BookService;
import cz.cvut.fel.nss.libraflow.common.dto.BookCreateDto;
import cz.cvut.fel.nss.libraflow.common.dto.BookDto;
import cz.cvut.fel.nss.libraflow.common.dto.PageResponse;
import cz.cvut.fel.nss.libraflow.common.security.JwtClaimsUtils;
import jakarta.validation.Valid;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * REST API pro správu katalogu knih.
 * <p>UC-04: Admin CRUD. Public GET endpointy pro browsing katalogu.</p>
 */
@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    private final BookService bookService;
    private final BookSearchRepository searchRepository;

    public BookController(BookService bookService, BookSearchRepository searchRepository) {
        this.bookService = bookService;
        this.searchRepository = searchRepository;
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
     * FR-03: Fulltextové vyhledávání přes Elasticsearch.
     * Výsledky se cachují v Hazelcast.
     */
    @GetMapping("/search")
    @Cacheable(value = CacheConfig.SEARCH_RESULTS_CACHE, key = "#q + '_' + #page + '_' + #size")
    public PageResponse<BookSearchDocument> search(
            @RequestParam(name = "q") String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<BookSearchDocument> result = searchRepository
                .findByTitleContainingOrDescriptionContainingOrAuthorNamesContaining(
                        q, q, q, PageRequest.of(page, size));
        return new PageResponse<>(result.getContent(), page, size, result.getTotalElements());
    }

    /**
     * UC-04: Admin - vytvoření knihy.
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
     * UC-04: Admin - úprava knihy.
     */
    @PutMapping("/{id}")
    public BookDto update(@PathVariable Long id, @Valid @RequestBody BookCreateDto dto) {
        requireAdmin();
        return bookService.update(id, dto);
    }

    /**
     * UC-04: Admin - smazání knihy.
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
