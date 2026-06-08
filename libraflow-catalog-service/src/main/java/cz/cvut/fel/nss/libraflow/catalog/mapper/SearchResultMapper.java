package cz.cvut.fel.nss.libraflow.catalog.mapper;

import cz.cvut.fel.nss.libraflow.catalog.search.BookSearchDocument;
import cz.cvut.fel.nss.libraflow.common.dto.SearchResultDto;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

/**
 * Mapper component for converting Elasticsearch documents into SearchResult DTOs.
 * This separates the search index model from the external API response model.
 */
@Component
public class SearchResultMapper {

    /**
     * Converts a single BookSearchDocument into a SearchResultDto.
     * @param doc the Elasticsearch document representing a book
     * @return the Data Transfer Object containing the search result data
     */
    public SearchResultDto toDto(BookSearchDocument doc) {
        return new SearchResultDto(
                doc.getId(),
                doc.getTitle(),
                doc.getIsbn(),
                doc.getDescription(),
                doc.getAuthorNames(),
                doc.getGenres(),
                doc.getAvailableCopies()
        );
    }

    /**
     * Maps an entire page of documents to a page of DTOs.
     * Used in {@link cz.cvut.fel.nss.libraflow.catalog.search.ElasticSearchClient}.
     *
     * @param page the paginated result of documents from Elasticsearch
     * @return a paginated result containing mapped DTOs
     */
    public Page<SearchResultDto> toDto(Page<BookSearchDocument> page) {
        return page.map(this::toDto);
    }
}