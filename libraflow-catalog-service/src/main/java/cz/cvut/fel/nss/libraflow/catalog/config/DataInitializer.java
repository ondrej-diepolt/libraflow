package cz.cvut.fel.nss.libraflow.catalog.config;

import cz.cvut.fel.nss.libraflow.catalog.model.Author;
import cz.cvut.fel.nss.libraflow.catalog.model.Book;
import cz.cvut.fel.nss.libraflow.catalog.repository.AuthorRepository;
import cz.cvut.fel.nss.libraflow.catalog.repository.BookRepository;
import cz.cvut.fel.nss.libraflow.catalog.search.BookSearchDocument;
import cz.cvut.fel.nss.libraflow.catalog.search.BookSearchRepository;
import cz.cvut.fel.nss.libraflow.common.model.Genre;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Seed data inicializátor pre CatalogService.
 *
 * <p><b>Čo robí:</b></p>
 * <ol>
 *   <li>Ak je DB prázdna, vytvorí základných autorov a knihy
 *       (idempotentné – beží len raz pri prvom spustení).</li>
 *   <li>Pri každom štarte re-indexuje všetky knihy z PostgreSQL
 *       do Elasticsearch – rieši situáciu keď ES kontajner
 *       reštartuje a stratí index.</li>
 * </ol>
 *
 * <p>Seed dáta: 7 autorov, 8 kníh (rovnaké ako pôvodný data.sql).</p>
 */
@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;
    private final BookSearchRepository searchRepository;

    public DataInitializer(AuthorRepository authorRepository,
                           BookRepository bookRepository,
                           BookSearchRepository searchRepository) {
        this.authorRepository = authorRepository;
        this.bookRepository = bookRepository;
        this.searchRepository = searchRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        log.info("DataInitializer: starting catalog seed + ES re-index...");
        seedIfEmpty();
        reindexElasticsearch();
        log.info("DataInitializer: done. Books in DB: {}, Books in ES: {}",
                bookRepository.count(), searchRepository.count());
    }

    // -------------------------------------------------------------------------
    // Seed DB (len ak prázdna)
    // -------------------------------------------------------------------------

    private void seedIfEmpty() {
        if (authorRepository.count() > 0) {
            log.info("DataInitializer: DB already has data – skipping seed");
            return;
        }
        log.info("DataInitializer: seeding authors and books...");

        // --- Autori ---
        Map<String, Author> authors = saveAuthors(List.of(
                new Author("George",    "Orwell"),
                new Author("J.R.R.",    "Tolkien"),
                new Author("Robert C.", "Martin"),
                new Author("Eric",      "Evans"),
                new Author("Sam",       "Newman"),
                new Author("Martin",    "Fowler"),
                new Author("Karel",     "Čapek")
        ));

        // --- Knihy ---
        saveBook("1984",
                "9780451524935",
                "Dystopian novel about totalitarianism",
                LocalDate.of(1949, 6, 8), 5,
                List.of(authors.get("Orwell")),
                List.of(Genre.FICTION, Genre.SCIENCE_FICTION));

        saveBook("Animal Farm",
                "9780451526342",
                "Allegorical novella reflecting events leading up to WWII",
                LocalDate.of(1945, 8, 17), 3,
                List.of(authors.get("Orwell")),
                List.of(Genre.FICTION));

        saveBook("The Lord of the Rings",
                "9780544003415",
                "Epic high-fantasy novel",
                LocalDate.of(1954, 7, 29), 4,
                List.of(authors.get("Tolkien")),
                List.of(Genre.FANTASY));

        saveBook("Clean Code",
                "9780132350884",
                "A handbook of agile software craftsmanship",
                LocalDate.of(2008, 8, 1), 6,
                List.of(authors.get("Martin")),
                List.of(Genre.EDUCATIONAL));

        saveBook("Domain-Driven Design",
                "9780321125217",
                "Tackling complexity in the heart of software",
                LocalDate.of(2003, 8, 22), 3,
                List.of(authors.get("Evans")),
                List.of(Genre.EDUCATIONAL));

        saveBook("Building Microservices",
                "9781492034025",
                "Designing fine-grained systems",
                LocalDate.of(2021, 8, 10), 4,
                List.of(authors.get("Newman")),
                List.of(Genre.EDUCATIONAL));

        saveBook("Patterns of Enterprise Application Architecture",
                "9780321127426",
                "Catalog of patterns for enterprise apps",
                LocalDate.of(2002, 11, 15), 2,
                List.of(authors.get("Fowler")),
                List.of(Genre.EDUCATIONAL));

        saveBook("R.U.R.",
                "9780486419268",
                "Rossumovi univerzální roboti",
                LocalDate.of(1920, 1, 25), 5,
                List.of(authors.get("Čapek")),
                List.of(Genre.DRAMA, Genre.SCIENCE_FICTION));

        log.info("DataInitializer: seeded {} authors, {} books",
                authorRepository.count(), bookRepository.count());
    }

    private Map<String, Author> saveAuthors(List<Author> authors) {
        List<Author> saved = authorRepository.saveAll(authors);
        // Keyed by lastName pre jednoduchý lookup
        return saved.stream().collect(Collectors.toMap(Author::getLastName, Function.identity()));
    }

    private void saveBook(String title, String isbn, String description,
                          LocalDate publishedDate, int copies,
                          List<Author> authors, List<Genre> genres) {
        if (bookRepository.existsByIsbn(isbn)) return;

        Book book = new Book(title, isbn, copies);
        book.setDescription(description);
        book.setPublishedDate(publishedDate);
        book.setAuthors(authors);
        book.setGenres(genres);
        bookRepository.save(book);
    }

    // -------------------------------------------------------------------------
    // Elasticsearch re-index (vždy pri štarte)
    // -------------------------------------------------------------------------

    private void reindexElasticsearch() {
        log.info("DataInitializer: re-indexing all books to Elasticsearch...");
        try {
            List<Book> books = bookRepository.findAll();
            List<BookSearchDocument> docs = books.stream()
                    .map(this::toSearchDocument)
                    .toList();
            searchRepository.saveAll(docs);
            log.info("DataInitializer: indexed {} books to Elasticsearch", docs.size());
        } catch (Exception ex) {
            // Elasticsearch nemusí byť ešte ready pri štarte – nie je fatálne
            log.warn("DataInitializer: ES re-index failed (ES may not be ready yet): {}", ex.getMessage());
        }
    }

    private BookSearchDocument toSearchDocument(Book book) {
        List<String> authorNames = book.getAuthors().stream()
                .map(Author::getFullName)
                .toList();
        return new BookSearchDocument(
                String.valueOf(book.getId()),
                book.getTitle(),
                book.getIsbn(),
                book.getDescription(),
                authorNames,
                book.getGenres(),
                book.getAvailableCopies()
        );
    }
}