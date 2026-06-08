package cz.cvut.fel.nss.libraflow.catalog.search;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;


public interface BookSearchRepository extends ElasticsearchRepository<BookSearchDocument, String> {

    /**
     * Full-text search
     */
    Page<BookSearchDocument> findByTitleContainingOrDescriptionContainingOrAuthorNamesContaining(
            String title, String description, String authorName, Pageable pageable);
}