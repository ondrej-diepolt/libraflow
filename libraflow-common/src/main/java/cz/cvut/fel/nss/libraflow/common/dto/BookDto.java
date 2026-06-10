package cz.cvut.fel.nss.libraflow.common.dto;

import cz.cvut.fel.nss.libraflow.common.model.Genre;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO for exposing book data over REST, including its authors and available copies.
 */
public class BookDto {
    private Long id;
    private String title;
    private String isbn;
    private String description;
    private LocalDate publishedDate;
    private Integer totalCopies;
    private Integer availableCopies;
    private List<Genre> genres = new ArrayList<>();
    private List<AuthorDto> authors = new ArrayList<>();

    public BookDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getPublishedDate() { return publishedDate; }
    public void setPublishedDate(LocalDate publishedDate) { this.publishedDate = publishedDate; }
    public Integer getTotalCopies() { return totalCopies; }
    public void setTotalCopies(Integer totalCopies) { this.totalCopies = totalCopies; }
    public Integer getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(Integer availableCopies) { this.availableCopies = availableCopies; }
    public List<Genre> getGenres() { return genres; }
    public void setGenres(List<Genre> genres) { this.genres = genres; }
    public List<AuthorDto> getAuthors() { return authors; }
    public void setAuthors(List<AuthorDto> authors) { this.authors = authors; }
}