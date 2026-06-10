package cz.cvut.fel.nss.libraflow.common.dto;

import cz.cvut.fel.nss.libraflow.common.model.Genre;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO for the create/update book request input (UC-04).
 *
 * <p>Validation runs automatically via @Valid in the controller; the ISBN must be
 * a valid ISBN-10 or ISBN-13.</p>
 */
public class BookCreateDto {
    @NotBlank @Size(max = 255) private String title;
    @NotBlank
    @Pattern(regexp = "^(?:\\d{9}[\\dX]|\\d{13})$", message = "ISBN must be valid ISBN-10 or ISBN-13")
    private String isbn;
    @Size(max = 2000) private String description;
    private LocalDate publishedDate;
    @NotNull @PositiveOrZero private Integer totalCopies;
    private List<Genre> genres = new ArrayList<>();
    private List<Long> authorIds = new ArrayList<>();

    public BookCreateDto() {}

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
    public List<Genre> getGenres() { return genres; }
    public void setGenres(List<Genre> genres) { this.genres = genres; }
    public List<Long> getAuthorIds() { return authorIds; }
    public void setAuthorIds(List<Long> authorIds) { this.authorIds = authorIds; }
}