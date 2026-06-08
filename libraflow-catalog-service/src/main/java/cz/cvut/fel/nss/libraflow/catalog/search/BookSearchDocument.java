package cz.cvut.fel.nss.libraflow.catalog.search;

import cz.cvut.fel.nss.libraflow.catalog.model.Author;
import cz.cvut.fel.nss.libraflow.catalog.model.Book;
import cz.cvut.fel.nss.libraflow.common.model.Genre;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.io.Serializable;
import java.util.List;

/**
 * Read model for Elasticsearch - CQRS pattern.
 * Write path: BookRepository (PostgreSQL)
 * Read path: BookSearchRepository (Elasticsearch)
 */
@Document(indexName = "books")
public class BookSearchDocument {
    @Id
    private String id;

    @Field(type = FieldType.Text, analyzer = "standard")
    private String title;

    @Field(type = FieldType.Keyword)
    private String isbn;

    @Field(type = FieldType.Text, analyzer = "standard")
    private String description;

    @Field(type = FieldType.Text, analyzer = "standard")
    private List<String> authorNames;

    @Field(type = FieldType.Keyword)
    private List<Genre> genres;

    @Field(type = FieldType.Integer)
    private Integer availableCopies;

    public BookSearchDocument() {}

    public BookSearchDocument(String id, String title, String isbn, String description,
                              List<String> authorNames, List<Genre> genres, Integer availableCopies) {
        this.id = id; this.title = title; this.isbn = isbn; this.description = description;
        this.authorNames = authorNames; this.genres = genres; this.availableCopies = availableCopies;
    }

    public BookSearchDocument(Book book){
        this.id = String.valueOf(book.getId());
        this.title = book.getTitle();
        this.isbn =book.getIsbn();
        this.description = book.getDescription();
        this.authorNames = book.getAuthors().stream().map(Author::getFullName).toList();
        this.genres = book.getGenres();
        this.availableCopies = book.getAvailableCopies();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<String> getAuthorNames() { return authorNames; }
    public void setAuthorNames(List<String> authorNames) { this.authorNames = authorNames; }
    public List<Genre> getGenres() { return genres; }
    public void setGenres(List<Genre> genres) { this.genres = genres; }
    public Integer getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(Integer availableCopies) { this.availableCopies = availableCopies; }
}