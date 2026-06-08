package cz.cvut.fel.nss.libraflow.catalog.service;

import cz.cvut.fel.nss.libraflow.catalog.model.Book;
import cz.cvut.fel.nss.libraflow.common.dto.BookCreateDto;
import cz.cvut.fel.nss.libraflow.common.dto.BookDto;

import java.util.List;

/**
 * Facade interface for book management operations.
 */
public interface BookService {
    BookDto create(BookCreateDto dto);
    BookDto update(Long id, BookCreateDto dto);
    void delete(Long id);
    BookDto findById(Long id);
    List<BookDto> findAll();
    void increaseAvailability(Book book);
    void decreaseAvailability(Book book);
}
