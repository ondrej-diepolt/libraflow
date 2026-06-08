package cz.cvut.fel.nss.libraflow.catalog.search;

import cz.cvut.fel.nss.libraflow.catalog.mapper.SearchResultMapper;
import cz.cvut.fel.nss.libraflow.catalog.model.Book;
import cz.cvut.fel.nss.libraflow.common.dto.SearchResultDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

/**
 * Elasticsearch implementation of {@link SearchClient}.
 * BookServiceImpl depends only on SearchClient — this class can be swapped
 * for any other implementation without changing the core business logic.
 */
@Component
public class ElasticSearchClient implements SearchClient {

    private static final Logger log = LoggerFactory.getLogger(ElasticSearchClient.class);

    private final BookSearchRepository searchRepository;
    private final SearchResultMapper searchResultMapper;

    public ElasticSearchClient(BookSearchRepository searchRepository, SearchResultMapper searchResultMapper) {
        this.searchRepository = searchRepository;
        this.searchResultMapper = searchResultMapper;
    }

    /**
     * Indexes a newly created or updated book into Elasticsearch.
     */
    @Override
    @CircuitBreaker(name = "elasticsearch", fallbackMethod = "saveFallback")
    public void save(Book book) {
        BookSearchDocument doc = new BookSearchDocument(book);
        searchRepository.save(doc);
        log.debug("Indexed book id={} into Elasticsearch", book.getId());
    }

    /**
     * Deletes a book from the Elasticsearch index.
     */
    @Override
    @CircuitBreaker(name = "elasticsearch", fallbackMethod = "deleteFallback")
    public void delete(String id) {
        searchRepository.deleteById(id);
        log.debug("Deleted book id={} from Elasticsearch", id);
    }

    /**
     * Performs a full-text search query against Elasticsearch and maps the results to DTOs.
     */
    @Override
    @CircuitBreaker(name = "elasticsearch", fallbackMethod = "searchFallback")
    public Page<SearchResultDto> search(String query, Pageable pageable) {
        return searchResultMapper.toDto(
                searchRepository.findByTitleContainingOrDescriptionContainingOrAuthorNamesContaining(
                        query, query, query, pageable));
    }

    // --- Fallback Methods (Triggered when Circuit Breaker is OPEN) ---

    public void saveFallback(Book book, Exception ex) {
        log.error("CircuitBreaker open - failed to index book id={} into Elasticsearch: {}",
                book.getId(), ex.getMessage());
    }

    public void deleteFallback(String id, Exception ex) {
        log.error("CircuitBreaker open - failed to delete book id={} from Elasticsearch: {}",
                id, ex.getMessage());
    }

    public Page<SearchResultDto> searchFallback(String query, Pageable pageable, Exception ex) {
        log.error("CircuitBreaker open - Elasticsearch search unavailable for query='{}': {}",
                query, ex.getMessage());
        return Page.empty(pageable); // Graceful degradation: return empty results instead of crashing
    }
}