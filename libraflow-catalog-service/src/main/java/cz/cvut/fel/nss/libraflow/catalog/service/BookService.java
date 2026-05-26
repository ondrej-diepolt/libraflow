package cz.cvut.fel.nss.libraflow.catalog.service;

import cz.cvut.fel.nss.libraflow.catalog.cache.CacheConfig;
import cz.cvut.fel.nss.libraflow.catalog.kafka.CatalogEventPublisher;
import cz.cvut.fel.nss.libraflow.catalog.model.Author;
import cz.cvut.fel.nss.libraflow.catalog.model.Book;
import cz.cvut.fel.nss.libraflow.catalog.repository.AuthorRepository;
import cz.cvut.fel.nss.libraflow.catalog.repository.BookRepository;
import cz.cvut.fel.nss.libraflow.catalog.search.BookSearchDocument;
import cz.cvut.fel.nss.libraflow.catalog.search.BookSearchRepository;
import cz.cvut.fel.nss.libraflow.common.dto.AuthorDto;
import cz.cvut.fel.nss.libraflow.common.dto.BookCreateDto;
import cz.cvut.fel.nss.libraflow.common.dto.BookDto;
import cz.cvut.fel.nss.libraflow.common.events.BookDeleted;
import cz.cvut.fel.nss.libraflow.common.exception.ConflictException;
import cz.cvut.fel.nss.libraflow.common.exception.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

import java.util.List;
import java.util.Optional;

/**
 * BookService - business logika pro správu knih (UC-04).
 * <ul>
 *   <li>CRUD nad PostgreSQL (write side - CQRS pattern)</li>
 *   <li>Sync do Elasticsearch (read side)</li>
 *   <li>Hazelcast cache pro detail + search results</li>
 *   <li>Kafka producer při destructive operations (BookDeleted)</li>
 * </ul>
 */
@Service
public class BookService {

    private static final Logger log = LoggerFactory.getLogger(BookService.class);

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final BookSearchRepository searchRepository;
    private final CatalogEventPublisher eventPublisher;

    public BookService(BookRepository bookRepository, AuthorRepository authorRepository,
                       BookSearchRepository searchRepository, CatalogEventPublisher eventPublisher) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.searchRepository = searchRepository;
        this.eventPublisher = eventPublisher;
    }

    /**
     * UC-04 (create): admin přidá novou knihu.
     * <p>Operace: PostgreSQL persist → Elasticsearch index → invalidate search cache.</p>
     */
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.SEARCH_RESULTS_CACHE, allEntries = true)
    })
    public BookDto create(BookCreateDto dto) {
        if (bookRepository.existsByIsbn(dto.getIsbn())) {
            throw new ConflictException("Book with ISBN " + dto.getIsbn() + " already exists");
        }

        Book book = new Book(dto.getTitle(), dto.getIsbn(), dto.getTotalCopies());
        book.setDescription(dto.getDescription());
        book.setPublishedDate(dto.getPublishedDate());
        book.setGenres(dto.getGenres());

        List<Author> authors = authorRepository.findAllById(dto.getAuthorIds());
        if (authors.size() != dto.getAuthorIds().size()) {
            throw new NotFoundException("Some authorIds not found");
        }
        book.setAuthors(authors);

        book = bookRepository.save(book);
        indexInElasticsearch(book);

        log.info("Created book id={} isbn={}", book.getId(), book.getIsbn());
        return toDto(book);
    }

    /**
     * UC-04 (update): admin upraví knihu.
     */
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.BOOKS_CACHE, key = "#id"),
            @CacheEvict(value = CacheConfig.SEARCH_RESULTS_CACHE, allEntries = true)
    })
    public BookDto update(Long id, BookCreateDto dto) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Book", id));

        // Kontrola unikátnosti ISBN při změně
        if (!book.getIsbn().equals(dto.getIsbn()) && bookRepository.existsByIsbn(dto.getIsbn())) {
            throw new ConflictException("Book with ISBN " + dto.getIsbn() + " already exists");
        }

        book.setTitle(dto.getTitle());
        book.setIsbn(dto.getIsbn());
        book.setDescription(dto.getDescription());
        book.setPublishedDate(dto.getPublishedDate());
        // Pozn.: totalCopies meníme opatrně - availableCopies musí zůstat <= totalCopies
        int delta = dto.getTotalCopies() - book.getTotalCopies();
        book.setTotalCopies(dto.getTotalCopies());
        book.setAvailableCopies(Math.max(0, book.getAvailableCopies() + delta));
        book.setGenres(dto.getGenres());

        List<Author> authors = authorRepository.findAllById(dto.getAuthorIds());
        book.setAuthors(authors);

        book = bookRepository.save(book);
        indexInElasticsearch(book);

        log.info("Updated book id={}", id);
        return toDto(book);
    }

    /**
     * UC-04 (delete).
     */
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.BOOKS_CACHE, key = "#id"),
            @CacheEvict(value = CacheConfig.SEARCH_RESULTS_CACHE, allEntries = true)
    })
    public void delete(Long id) {
        if (!bookRepository.existsById(id)) {
            throw NotFoundException.of("Book", id);
        }
        bookRepository.deleteById(id);
        searchRepository.deleteById(String.valueOf(id));
        eventPublisher.publishBookDeleted(new BookDeleted(id, "Deleted by admin"));
        log.info("Deleted book id={}", id);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.BOOKS_CACHE, key = "#id")
    public BookDto findById(Long id) {
        return toDto(bookRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Book", id)));
    }

    @Transactional(readOnly = true)
    public List<BookDto> findAll() {
        return bookRepository.findAll().stream().map(this::toDto).toList();
    }

    /**
     * Helper pro indexaci knihy do Elasticsearch po každé write operaci.
     */
    @CircuitBreaker(name = "elasticsearch", fallbackMethod = "indexInElasticsearchFallback")
    private void indexInElasticsearch(Book book) {
        BookSearchDocument doc = new BookSearchDocument(
                String.valueOf(book.getId()),
                book.getTitle(),
                book.getIsbn(),
                book.getDescription(),
                book.getAuthors().stream().map(Author::getFullName).toList(),
                book.getGenres(),
                book.getAvailableCopies()
        );
        searchRepository.save(doc);
        log.debug("Indexed book id={} into elasticsearch", book.getId());
    }

    private void indexInElasticsearchFallback(Book book, Exception ex) {
        log.error("CircuitBreaker open - failed to index book id={} into elasticsearch: {}",
                book.getId(), ex.getMessage());
    }

    /**
     * Re-index po Kafka eventu (Saga update availableCopies).
     */
    @Transactional(readOnly = true)
    public void reindex(Long bookId) {
        Optional<Book> book = bookRepository.findById(bookId);
        book.ifPresent(this::indexInElasticsearch);
    }

    /**
     * Re-index všetkých kníh do Elasticsearch.
     * Volané z DataInitializer pri štarte – rieši situáciu
     * keď ES kontajner reštartuje a stratí index.
     */
    @Transactional(readOnly = true)
    public void reindexAll() {
        List<Book> all = bookRepository.findAll();
        all.forEach(this::indexInElasticsearch);
        log.info("reindexAll: indexed {} books to Elasticsearch", all.size());
    }

    private BookDto toDto(Book b) {
        BookDto dto = new BookDto();
        dto.setId(b.getId());
        dto.setTitle(b.getTitle());
        dto.setIsbn(b.getIsbn());
        dto.setDescription(b.getDescription());
        dto.setPublishedDate(b.getPublishedDate());
        dto.setTotalCopies(b.getTotalCopies());
        dto.setAvailableCopies(b.getAvailableCopies());
        dto.setGenres(b.getGenres());
        dto.setAuthors(b.getAuthors().stream()
                .map(a -> new AuthorDto(a.getId(), a.getFirstName(), a.getLastName()))
                .toList());
        return dto;
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.BOOKS_CACHE, key = "#book.id"),
            @CacheEvict(value = CacheConfig.SEARCH_RESULTS_CACHE, allEntries = true)
    })
    public void decreaseAvailability(Book book) {
        book.decreaseAvailableCopies();
        bookRepository.save(book);
        reindex(book.getId());
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.BOOKS_CACHE, key = "#book.id"),
            @CacheEvict(value = CacheConfig.SEARCH_RESULTS_CACHE, allEntries = true)
    })
    public void increaseAvailability(Book book) {
        book.increaseAvailableCopies();
        bookRepository.save(book);
        reindex(book.getId());
    }
}