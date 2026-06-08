package cz.cvut.fel.nss.libraflow.common.dto;

import cz.cvut.fel.nss.libraflow.common.model.Genre;

import java.io.Serializable;
import java.util.List;

/**
 * Domain DTO for search results.
 * Independent of specific fulltext search implementation (Elasticsearch/Meilisearch).
 */
public class SearchResultDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String title;
    private final String isbn;
    private final String description;
    private final List<String> authorNames;
    private final List<Genre> genres;
    private final Integer availableCopies;

    public SearchResultDto(String id, String title, String isbn, String description,
                           List<String> authorNames, List<Genre> genres, Integer availableCopies) {
        this.id = id;
        this.title = title;
        this.isbn = isbn;
        this.description = description;
        this.authorNames = authorNames;
        this.genres = genres;
        this.availableCopies = availableCopies;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getIsbn() { return isbn; }
    public String getDescription() { return description; }
    public List<String> getAuthorNames() { return authorNames; }
    public List<Genre> getGenres() { return genres; }
    public Integer getAvailableCopies() { return availableCopies; }
}