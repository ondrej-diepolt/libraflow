package cz.cvut.fel.nss.libraflow.catalog.repository;

import cz.cvut.fel.nss.libraflow.catalog.model.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for Author entity operations.
 * Inherits standard CRUD and pagination methods from JpaRepository.
 */
@Repository
public interface AuthorRepository extends JpaRepository<Author, Long> {
}