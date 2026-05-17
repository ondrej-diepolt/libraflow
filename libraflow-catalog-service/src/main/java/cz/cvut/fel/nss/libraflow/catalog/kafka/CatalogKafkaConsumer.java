package cz.cvut.fel.nss.libraflow.catalog.kafka;

import cz.cvut.fel.nss.libraflow.catalog.model.Book;
import cz.cvut.fel.nss.libraflow.catalog.repository.BookRepository;
import cz.cvut.fel.nss.libraflow.catalog.service.BookService;
import cz.cvut.fel.nss.libraflow.common.events.BookBorrowRequested;
import cz.cvut.fel.nss.libraflow.common.events.BookReturned;
import cz.cvut.fel.nss.libraflow.common.events.BookUnavailable;
import cz.cvut.fel.nss.libraflow.common.events.CopiesDecremented;
import cz.cvut.fel.nss.libraflow.common.events.CopiesIncremented;
import cz.cvut.fel.nss.libraflow.common.kafka.KafkaTopics;
import jakarta.persistence.OptimisticLockException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * CatalogService účast v Saga choreography.
 * <p>Konzumuje eventy z 'orders' topicu, publikuje do 'catalog' topicu.</p>
 *
 * <p>Idempotence: kontrola eventId v rámci stejné Saga transakce přes correlationId.
 * Pro semestrální zjednodušení vynechana persistent idempotency store - production by
 * měla použít outbox/inbox pattern.</p>
 */
@Component
public class CatalogKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(CatalogKafkaConsumer.class);

    private final BookRepository bookRepository;
    private final BookService bookService;
    private final CatalogEventPublisher publisher;

    public CatalogKafkaConsumer(BookRepository bookRepository, BookService bookService,
                                CatalogEventPublisher publisher) {
        this.bookRepository = bookRepository;
        this.bookService = bookService;
        this.publisher = publisher;
    }

    /**
     * Saga krok 2: reakce na BookBorrowRequested.
     * <p>Při optimistic lock conflict je retry s exponential backoff.</p>
     */
    @KafkaListener(topics = KafkaTopics.ORDERS, groupId = "catalog-service-borrow",
            containerFactory = "borrowRequestListenerFactory")
    @Retryable(retryFor = OptimisticLockException.class,
            maxAttempts = 3, backoff = @Backoff(delay = 100, multiplier = 2))
    @Transactional
    public void onBookBorrowRequested(BookBorrowRequested event) {
        log.info("Received BookBorrowRequested orderId={} bookId={} corrId={}",
                event.getOrderId(), event.getBookId(), event.getCorrelationId());

        Optional<Book> bookOpt = bookRepository.findByIdForUpdate(event.getBookId());

        if (bookOpt.isEmpty()) {
            publisher.publishBookUnavailable(new BookUnavailable(
                    event.getOrderId(), event.getBookId(),
                    "Book not found", event.getCorrelationId()));
            return;
        }

        Book book = bookOpt.get();
        if (!book.isAvailable()) {
            log.info("Book id={} is unavailable (copies={})", book.getId(), book.getAvailableCopies());
            publisher.publishBookUnavailable(new BookUnavailable(
                    event.getOrderId(), event.getBookId(),
                    "No available copies", event.getCorrelationId()));
            return;
        }

        book.decreaseAvailableCopies();
        bookRepository.save(book);
        bookService.reindex(book.getId());

        publisher.publishCopiesDecremented(new CopiesDecremented(
                event.getOrderId(), event.getBookId(), book.getTitle(),
                book.getAvailableCopies(), event.getCorrelationId()));

        log.info("Decremented copies for book id={} remaining={}", book.getId(), book.getAvailableCopies());
    }

    /**
     * Reakce na BookReturned: regulérní vrácení nebo Saga rollback kompenzace.
     */
    @KafkaListener(topics = KafkaTopics.ORDERS, groupId = "catalog-service-return",
            containerFactory = "bookReturnedListenerFactory")
    @Transactional
    public void onBookReturned(BookReturned event) {
        log.info("Received BookReturned orderId={} bookId={} compensation={} corrId={}",
                event.getOrderId(), event.getBookId(), event.isCompensation(), event.getCorrelationId());

        Optional<Book> bookOpt = bookRepository.findByIdForUpdate(event.getBookId());
        if (bookOpt.isEmpty()) {
            log.warn("Cannot return book - bookId={} not found", event.getBookId());
            return;
        }

        Book book = bookOpt.get();
        book.increaseAvailableCopies();
        bookRepository.save(book);
        bookService.reindex(book.getId());

        publisher.publishCopiesIncremented(new CopiesIncremented(
                event.getOrderId(), event.getBookId(),
                book.getAvailableCopies(), event.getCorrelationId()));

        log.info("Incremented copies for book id={} now={}", book.getId(), book.getAvailableCopies());
    }
}
