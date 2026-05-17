package cz.cvut.fel.nss.libraflow.catalog.service;

import cz.cvut.fel.nss.libraflow.catalog.model.Author;
import cz.cvut.fel.nss.libraflow.catalog.repository.AuthorRepository;
import cz.cvut.fel.nss.libraflow.common.dto.AuthorDto;
import cz.cvut.fel.nss.libraflow.common.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthorService {

    private final AuthorRepository authorRepository;

    public AuthorService(AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
    }

    @Transactional
    public AuthorDto create(AuthorDto dto) {
        Author author = new Author(dto.getFirstName(), dto.getLastName());
        author = authorRepository.save(author);
        return toDto(author);
    }

    @Transactional(readOnly = true)
    public AuthorDto findById(Long id) {
        return toDto(authorRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Author", id)));
    }

    @Transactional(readOnly = true)
    public List<AuthorDto> findAll() {
        return authorRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional
    public void deleteById(Long id) {
        if (!authorRepository.existsById(id)) {
            throw NotFoundException.of("Author", id);
        }
        authorRepository.deleteById(id);
    }

    private AuthorDto toDto(Author a) {
        return new AuthorDto(a.getId(), a.getFirstName(), a.getLastName());
    }
}
