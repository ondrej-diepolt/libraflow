package cz.cvut.fel.nss.libraflow.catalog.mapper;

import cz.cvut.fel.nss.libraflow.catalog.search.BookSearchDocument;
import cz.cvut.fel.nss.libraflow.common.dto.SearchResultDto;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
public class SearchResultMapper {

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
     * Mapuje celú stránku dokumentov na stránku DTO.
     * Používané v {@link cz.cvut.fel.nss.libraflow.catalog.search.ElasticSearchClient}.
     */
    public Page<SearchResultDto> toDto(Page<BookSearchDocument> page) {
        return page.map(this::toDto);
    }
}