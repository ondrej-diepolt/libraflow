package cz.cvut.fel.nss.libraflow.user.service;

import cz.cvut.fel.nss.libraflow.common.dto.UserDto;
import cz.cvut.fel.nss.libraflow.common.dto.UserRegistrationDto;
import cz.cvut.fel.nss.libraflow.user.model.User;

/**
 * Application service for user management: UC-05 registration and lookups used
 * by the Auth Server during login.
 */
public interface UserService {

    UserDto register(UserRegistrationDto dto);

    UserDto findById(Long id);

    UserDto findByUsername(String username);

    /**
     * Returns the full {@link User} entity including the password hash.
     * Internal use only (Auth Server credential check) - never expose via public REST.
     */
    User findUserEntityByUsername(String username);
}