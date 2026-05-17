package cz.cvut.fel.nss.libraflow.user.repository;

import cz.cvut.fel.nss.libraflow.user.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository pro entity User.
 *
 * <p>Spring sám vygeneruje implementaci na základě jména metod
 * (např. <code>findByUsername</code> → SQL <code>WHERE username = ?</code>).</p>
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Najde uživatele podle username. Použito Auth Serverem při loginu.
     */
    Optional<User> findByUsername(String username);

    /**
     * Najde uživatele podle e-mailu. Použito pro lookup při notifikacích.
     */
    Optional<User> findByEmail(String email);

    /**
     * Kontrola unikátnosti username při registraci.
     */
    boolean existsByUsername(String username);

    /**
     * Kontrola unikátnosti e-mailu při registraci.
     */
    boolean existsByEmail(String email);
}