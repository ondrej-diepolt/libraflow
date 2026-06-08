package cz.cvut.fel.nss.libraflow.catalog.service;

import cz.cvut.fel.nss.libraflow.catalog.cache.CacheConfig;
import cz.cvut.fel.nss.libraflow.catalog.kafka.CatalogEventPublisher;
import cz.cvut.fel.nss.libraflow.catalog.mapper.BookMapper;
import cz.cvut.fel.nss.libraflow.catalog.model.Author;
import cz.cvut.fel.nss.libraflow.catalog.model.Book;
import cz.cvut.fel.nss.libraflow.catalog.repository.AuthorRepository;
import cz.cvut.fel.nss.libraflow.catalog.repository.BookRepository;
import cz.cvut.fel.nss.libraflow.catalog.search.SearchClient;
import cz.cvut.fel.nss.libraflow.common.dto.BookCreateDto;
import cz.cvut.fel.nss.libraflow.common.dto.BookDto;
import cz.cvut.fel.nss.libraflow.common.dto.PageResponse;
import cz.cvut.fel.nss.libraflow.common.dto.SearchResultDto;
import cz.cvut.fel.nss.libraflow.common.events.BookDeleted;
import cz.cvut.fel.nss.libraflow.common.exception.ConflictException;
import cz.cvut.fel.nss.libraflow.common.exception.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * BookService - business logic for book management (UC-04).
 * <ul>
 * <li>CRUD operations in PostgreSQL (Write Side - CQRS pattern)</li>
 * <li>Synchronization with search index via {@link SearchClient} (Read Side) - technology independent</li>
 * <li>Hazelcast cache for book details and search results</li>
 * <li>Kafka producer for destructive operations (e.g., BookDeleted event)</li>
 * </ul>
 */
@Service
public class BookServiceImpl implements BookService {

    private static final Logger log = LoggerFactory.getLogger(BookServiceImpl.class);

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final SearchClient searchClient;
    private final CatalogEventPublisher eventPublisher;
    private final BookMapper bookMapper;

    public BookServiceImpl(BookRepository bookRepository,
                           AuthorRepository authorRepository,
                           SearchClient searchClient,
                           CatalogEventPublisher eventPublisher,
                           BookMapper bookMapper) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.searchClient = searchClient;
        this.eventPublisher = eventPublisher;
        this.bookMapper = bookMapper;
    }

    /**
     * Admin creates a book entity from {@link BookCreateDto}.
     * <p>Operation steps:</p>
     * <ul>
     * <li>Persist to PostgreSQL</li>
     * <li>Sync with search index</li>
     * <li>Invalidate search cache</li>
     * </ul>
     */
    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.SEARCH_RESULTS_CACHE, allEntries = true)
    })
    public BookDto create(BookCreateDto dto) {
        if (bookRepository.existsByIsbn(dto.getIsbn())) {
            throw new ConflictException("Book with ISBN " + dto.getIsbn() + " already exists");
        }

        Book book = bookMapper.toEntity(dto);
        // Keeping manual author selection to keep mapper simple, and avoiding extra dependency
        List<Author> authors = authorRepository.findAllById(dto.getAuthorIds());
        if (authors.size() != dto.getAuthorIds().size()) {
            throw new NotFoundException("Some authorIds not found");
        }
        book.setAuthors(authors);

        book = bookRepository.save(book);
        searchClient.save(book);

        log.info("Created book id={} isbn={}", book.getId(), book.getIsbn());
        return bookMapper.toDto(book);
    }

    /**
     * UC-04 (update): Admin modifies an existing book.
     */
    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.BOOKS_CACHE, key = "#id"),
            @CacheEvict(value = CacheConfig.SEARCH_RESULTS_CACHE, allEntries = true)
    })
    public BookDto update(Long id, BookCreateDto dto) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Book", id));

        if (!book.getIsbn().equals(dto.getIsbn()) && bookRepository.existsByIsbn(dto.getIsbn())) {
            throw new ConflictException("Book with ISBN " + dto.getIsbn() + " already exists");
        }

        book = bookMapper.updateEntityFromDto(dto, book);
        // Manual author selection
        List<Author> authors = authorRepository.findAllById(dto.getAuthorIds());
        book.setAuthors(authors);

        book = bookRepository.save(book);
        searchClient.save(book);

        log.info("Updated book id={}", id);
        return bookMapper.toDto(book);
    }

    /**
     * UC-04 (delete): Admin deletes a book.
     */
    @Override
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
        searchClient.delete(String.valueOf(id));
        eventPublisher.publishBookDeleted(new BookDeleted(id, "Deleted by admin"));
        log.info("Deleted book id={}", id);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.BOOKS_CACHE, key = "#id")
    public BookDto findById(Long id) {
        return bookMapper.toDto(bookRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Book", id)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookDto> findAll() {
        return bookRepository.findAll().stream().map(bookMapper::toDto).toList();
    }

    /**
     * Reindexes a book after Kafka events (e.g., change in availableCopies).
     */
    @Transactional(readOnly = true)
    public void reindex(Long bookId) {
        Optional<Book> book = bookRepository.findById(bookId);
        book.ifPresent(searchClient::save);
    }

    @Override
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

    @Override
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

    /**
     * Full-text search (FR-03).
     * The return type {@link SearchResultDto} is independent of the underlying search technology.
     */
    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.SEARCH_RESULTS_CACHE, key = "#q + '_' + #page + '_' + #size")
    public PageResponse<SearchResultDto> search(String q, int page, int size) {
        Page<SearchResultDto> result = searchClient.search(q, PageRequest.of(page, size));
        return new PageResponse<>(result.getContent(), page, size, result.getTotalElements());
    }
}