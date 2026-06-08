package cz.cvut.fel.nss.libraflow.catalog.service;

import cz.cvut.fel.nss.libraflow.catalog.mapper.AuthorMapper;
import cz.cvut.fel.nss.libraflow.catalog.model.Author;
import cz.cvut.fel.nss.libraflow.catalog.repository.AuthorRepository;
import cz.cvut.fel.nss.libraflow.common.dto.AuthorDto;
import cz.cvut.fel.nss.libraflow.common.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service for managing Author entities.
 */
@Service
public class AuthorServiceImpl implements AuthorService{

    private final AuthorRepository authorRepository;
    private final AuthorMapper authorMapper;

    public AuthorServiceImpl(AuthorRepository authorRepository, AuthorMapper authorMapper) {
        this.authorRepository = authorRepository;
        this.authorMapper = authorMapper;
    }

    /**
     * Creates a new author.
     *
     * @param dto the author data
     * @return the created author as a DTO
     */
    @Transactional
    public AuthorDto create(AuthorDto dto) {
        Author author = authorMapper.toEntity(dto);
        author = authorRepository.save(author);
        return authorMapper.toDto(author);
    }

    /**
     * Retrieves an author by ID.
     *
     * @param id the author ID
     * @return the author DTO
     * @throws NotFoundException if the author does not exist
     */
    @Transactional(readOnly = true)
    public AuthorDto findById(Long id) {
        return authorMapper.toDto(authorRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Author", id)));
    }

    /**
     * Retrieves all authors.
     *
     * @return a list of all author DTOs
     */
    @Transactional(readOnly = true)
    public List<AuthorDto> findAll() {
        return authorRepository.findAll().stream().map(authorMapper::toDto).toList();
    }

    /**
     * Deletes an author by ID.
     *
     * @param id the author ID
     * @throws NotFoundException if the author does not exist
     */
    @Transactional
    public void deleteById(Long id) {
        if (!authorRepository.existsById(id)) {
            throw NotFoundException.of("Author", id);
        }
        authorRepository.deleteById(id);
    }

}