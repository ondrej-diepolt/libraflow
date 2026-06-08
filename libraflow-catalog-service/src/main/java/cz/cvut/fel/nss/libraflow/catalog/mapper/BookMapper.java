package cz.cvut.fel.nss.libraflow.catalog.mapper;

import cz.cvut.fel.nss.libraflow.catalog.model.Book;
import cz.cvut.fel.nss.libraflow.common.dto.AuthorDto;
import cz.cvut.fel.nss.libraflow.common.dto.BookCreateDto;
import cz.cvut.fel.nss.libraflow.common.dto.BookDto;
import org.springframework.stereotype.Component;

/**
 * Maps between Book entities and DTOs.
 */
@Component
public class BookMapper {

    /**
     * Converts DTO to entity. Initializes availableCopies.
     *
     * @param dto source DTO
     * @return new Book entity
     */
    public Book toEntity(BookCreateDto dto) {
        Book book = new Book();
        book.setTitle(dto.getTitle());
        book.setIsbn(dto.getIsbn());
        book.setDescription(dto.getDescription());
        book.setPublishedDate(dto.getPublishedDate());
        book.setTotalCopies(dto.getTotalCopies());
        book.setAvailableCopies(book.getTotalCopies());
        book.setGenres(dto.getGenres());
        return book;
    }

    /**
     * Converts entity to DTO. Maps authors.
     *
     * @param b source entity
     * @return new BookDto
     */
    public BookDto toDto(Book b) {
        BookDto dto = new BookDto();
        dto.setId(b.getId());
        dto.setTitle(b.getTitle());
        dto.setIsbn(b.getIsbn());
        dto.setDescription(b.getDescription());
        dto.setPublishedDate(b.getPublishedDate());
        dto.setTotalCopies(b.getTotalCopies());
        dto.setAvailableCopies(b.getAvailableCopies());
        dto.setGenres(b.getGenres());
        dto.setAuthors(b.getAuthors().stream()
                .map(a -> new AuthorDto(a.getId(), a.getFirstName(), a.getLastName()))
                .toList());
        return dto;
    }

    /**
     * Updates existing entity from DTO. Safely adjusts availableCopies.
     *
     * @param dto  source DTO
     * @param book entity to update
     * @return updated entity
     */
    public Book updateEntityFromDto(BookCreateDto dto, Book book) {
        book.setTitle(dto.getTitle());
        book.setIsbn(dto.getIsbn());
        book.setDescription(dto.getDescription());
        book.setPublishedDate(dto.getPublishedDate());

        int delta = dto.getTotalCopies() - book.getTotalCopies();
        book.setTotalCopies(dto.getTotalCopies());
        book.setAvailableCopies(Math.max(0, book.getAvailableCopies() + delta));

        book.setGenres(dto.getGenres());
        return book;
    }
}