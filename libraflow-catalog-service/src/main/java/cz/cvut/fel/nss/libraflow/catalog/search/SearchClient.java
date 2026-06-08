package cz.cvut.fel.nss.libraflow.catalog.search;

import cz.cvut.fel.nss.libraflow.catalog.model.Book;
import cz.cvut.fel.nss.libraflow.common.dto.SearchResultDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Abstraction over the underlying search technology (CQRS read side).
 * Implementations: {@link ElasticSearchClient}, etc.
 * This interface isolates the core business logic from specific search engines.
 */
public interface SearchClient {

    /**
     * Indexes a book into the search engine.
     * Called whenever a book is created or updated in the primary database.
     *
     * @param book the entity to be indexed
     */
    void save(Book book);

    /**
     * Removes a book from the search engine index.
     * Called when a book is completely deleted from the catalog.
     *
     * @param id the unique identifier (string) of the book to remove
     */
    void delete(String id);

    /**
     * Executes a full-text search query against the search engine.
     *
     * @param query    the user's search string
     * @param pageable pagination parameters (page number, size, sorting)
     * @return a paginated list of matching search results mapped to DTOs
     */
    Page<SearchResultDto> search(String query, Pageable pageable);
}