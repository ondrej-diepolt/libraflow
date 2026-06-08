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
 * Elasticsearch implementácia {@link SearchClient}.
 * BookServiceImpl závisí len na SearchClient — túto triedu je možné vymeniť
 * za ľubovoľnú inú implementáciu bez zmeny business logiky.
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

    @CircuitBreaker(name = "elasticsearch", fallbackMethod = "saveFallback")
    public void save(Book book) {
        BookSearchDocument doc = new BookSearchDocument(book);
        searchRepository.save(doc);
        log.debug("Indexed book id={} into Elasticsearch", book.getId());
    }

    @CircuitBreaker(name = "elasticsearch", fallbackMethod = "deleteFallback")
    public void delete(String id) {
        searchRepository.deleteById(id);
        log.debug("Deleted book id={} from Elasticsearch", id);
    }

    @CircuitBreaker(name = "elasticsearch", fallbackMethod = "searchFallback")
    public Page<SearchResultDto> search(String query, Pageable pageable) {
        return searchResultMapper.toDto(
                searchRepository.findByTitleContainingOrDescriptionContainingOrAuthorNamesContaining(
                        query, query, query, pageable));
    }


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
        return Page.empty(pageable);
    }
}