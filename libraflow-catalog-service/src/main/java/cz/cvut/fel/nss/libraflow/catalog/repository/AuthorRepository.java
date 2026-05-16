package cz.cvut.fel.nss.libraflow.catalog.repository;

import cz.cvut.fel.nss.libraflow.catalog.model.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuthorRepository extends JpaRepository<Author, Long> {
}
