package cz.cvut.fel.nss.libraflow.catalog.service;

import cz.cvut.fel.nss.libraflow.common.dto.AuthorDto;

import java.util.List;

public interface AuthorService {
    AuthorDto create(AuthorDto dto);
    AuthorDto findById(Long id);
    List<AuthorDto> findAll();
    void deleteById(Long id);
}
