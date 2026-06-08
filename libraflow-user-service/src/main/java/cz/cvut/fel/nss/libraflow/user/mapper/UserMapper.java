package cz.cvut.fel.nss.libraflow.user.mapper;

import cz.cvut.fel.nss.libraflow.common.dto.UserDto;
import cz.cvut.fel.nss.libraflow.common.dto.UserRegistrationDto;
import cz.cvut.fel.nss.libraflow.common.model.Role;
import cz.cvut.fel.nss.libraflow.user.model.User;
import org.springframework.stereotype.Component;

/**
 * Maps between {@link User} entities and their DTO representations.
 */
@Component
public class UserMapper {

    /**
     * Builds a new {@link User} for registration with the default MEMBER role.
     *
     * @param dto          validated registration request
     * @param passwordHash already-encoded password (hashing stays in the service)
     */
    public User toEntity(UserRegistrationDto dto, String passwordHash) {
        return new User(
                dto.getUsername(),
                dto.getEmail(),
                passwordHash,
                dto.getFirstName(),
                dto.getLastName(),
                Role.ROLE_MEMBER
        );
    }

    /**
     * Converts a {@link User} entity to its API representation (without the password hash).
     */
    public UserDto toDto(User user) {
        return new UserDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole()
        );
    }
}