package cz.cvut.fel.nss.libraflow.catalog.service;

import cz.cvut.fel.nss.libraflow.common.dto.AuthorDto;

import java.util.List;

/**
 * Business logic interface for managing Author entities.
 * Defines standard CRUD operations independent of the underlying implementation.
 */
public interface AuthorService {

    /**
     * Creates a new author in the catalog.
     *
     * @param dto the data transfer object containing author details
     * @return the created author as a DTO, including the newly assigned ID
     */
    AuthorDto create(AuthorDto dto);

    /**
     * Retrieves an author by their unique identifier.
     *
     * @param id the unique identifier of the author
     * @return the corresponding author DTO
     */
    AuthorDto findById(Long id);

    /**
     * Retrieves a list of all authors in the catalog.
     *
     * @return a list of author DTOs
     */
    List<AuthorDto> findAll();

    /**
     * Deletes an author from the catalog by their unique identifier.
     *
     * @param id the unique identifier of the author to be deleted
     */
    void deleteById(Long id);
}