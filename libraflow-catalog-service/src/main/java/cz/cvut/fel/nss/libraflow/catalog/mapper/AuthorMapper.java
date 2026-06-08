package cz.cvut.fel.nss.libraflow.catalog.mapper;

import cz.cvut.fel.nss.libraflow.catalog.model.Author;
import cz.cvut.fel.nss.libraflow.common.dto.AuthorDto;
import org.springframework.stereotype.Component;

@Component
public class AuthorMapper {
    public AuthorDto toDto(Author a) {
        return new AuthorDto(a.getId(), a.getFirstName(), a.getLastName());
    }

    public Author toEntity(AuthorDto dto) {
        return new Author(dto.getFirstName(), dto.getLastName());
    }
}
