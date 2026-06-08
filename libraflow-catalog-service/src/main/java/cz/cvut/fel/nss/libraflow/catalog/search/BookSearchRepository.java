package cz.cvut.fel.nss.libraflow.catalog.search;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.List;

public interface BookSearchRepository extends ElasticsearchRepository<BookSearchDocument, String> {

    /**
     * Full-text search across title and description (FR-03).
     */
    Page<BookSearchDocument> findByTitleContainingOrDescriptionContaining(
            String title, String description, Pageable pageable);

    List<BookSearchDocument> findByIsbn(String isbn);

    List<BookSearchDocument> findByAuthorNamesContaining(String authorName);

    Page<BookSearchDocument> findByTitleContainingOrDescriptionContainingOrAuthorNamesContaining(
            String title, String description, String authorName, Pageable pageable);
}