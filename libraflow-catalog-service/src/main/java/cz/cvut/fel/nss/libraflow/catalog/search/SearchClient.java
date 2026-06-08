package cz.cvut.fel.nss.libraflow.catalog.search;

import cz.cvut.fel.nss.libraflow.catalog.model.Book;
import cz.cvut.fel.nss.libraflow.common.dto.SearchResultDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Abstrakcia nad vyhľadávacou technológiou (CQRS read side).
 * Implementácie: {@link ElasticSearchClient}...
 */
public interface SearchClient {
    void save(Book book);
    void delete(String id);
    Page<SearchResultDto> search(String query, Pageable pageable);
}