package cz.cvut.fel.nss.libraflow.catalog.mapper;

import cz.cvut.fel.nss.libraflow.catalog.model.Author;
import cz.cvut.fel.nss.libraflow.common.dto.AuthorDto;
import org.springframework.stereotype.Component;

/**
 * Mapper component for converting between Author entities and AuthorDto objects.
 * Helps decouple the external API layer from the internal database model.
 */
@Component
public class AuthorMapper {

    /**
     * Converts an Author database entity to a Data Transfer Object (DTO).
     */
    public AuthorDto toDto(Author a) {
        return new AuthorDto(a.getId(), a.getFirstName(), a.getLastName());
    }

    /**
     * Converts an Author DTO back to a database entity.
     */
    public Author toEntity(AuthorDto dto) {
        return new Author(dto.getFirstName(), dto.getLastName());
    }
}