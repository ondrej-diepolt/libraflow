package cz.cvut.fel.nss.libraflow.user.repository;

import cz.cvut.fel.nss.libraflow.user.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for {@link User} entities.
 *
 * <p>Spring derives the implementation from the method names
 * (e.g. <code>findByUsername</code> -> SQL <code>WHERE username = ?</code>).</p>
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /** Finds a user by username. Used by the Auth Server during login. */
    Optional<User> findByUsername(String username);

    /** Finds a user by e-mail. Used for notification lookups. */
    Optional<User> findByEmail(String email);

    /** Username uniqueness check during registration. */
    boolean existsByUsername(String username);

    /** E-mail uniqueness check during registration. */
    boolean existsByEmail(String email);
}