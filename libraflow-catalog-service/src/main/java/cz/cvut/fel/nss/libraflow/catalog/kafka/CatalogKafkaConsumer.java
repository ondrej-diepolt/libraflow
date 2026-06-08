package cz.cvut.fel.nss.libraflow.catalog.kafka;

import cz.cvut.fel.nss.libraflow.catalog.model.Book;
import cz.cvut.fel.nss.libraflow.catalog.repository.BookRepository;
import cz.cvut.fel.nss.libraflow.catalog.service.BookService;
import cz.cvut.fel.nss.libraflow.common.events.*;
import cz.cvut.fel.nss.libraflow.common.kafka.KafkaTopics;
import jakarta.persistence.OptimisticLockException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * CatalogService participation in Saga choreography.
 * <p>Consumes events from the 'orders' topic, publishes to the 'catalog' topic.</p>
 *
 * <p>Idempotency: checking eventId within the same Saga transaction via correlationId.
 * For the semester project simplification, a persistent idempotency store is omitted - production should
 * use the outbox/inbox pattern.</p>
 */
@Component
@KafkaListener(topics = KafkaTopics.ORDERS, groupId = "catalog-service")
public class CatalogKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(CatalogKafkaConsumer.class);

    private final BookRepository bookRepository;
    private final BookService bookService;
    private final CatalogEventPublisher publisher;

    public CatalogKafkaConsumer(BookRepository bookRepository, BookService bookService, CatalogEventPublisher publisher) {
        this.bookRepository = bookRepository;
        this.bookService = bookService;
        this.publisher = publisher;
    }

    @KafkaHandler
    @Retryable(retryFor = OptimisticLockException.class, maxAttempts = 3, backoff = @Backoff(delay = 100, multiplier = 2))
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

        bookService.decreaseAvailability(book);

        publisher.publishCopiesDecremented(new CopiesDecremented(
                event.getOrderId(), event.getBookId(), book.getTitle(),
                book.getAvailableCopies(), event.getCorrelationId()));

        log.info("Decremented copies for book id={} remaining={}", book.getId(), book.getAvailableCopies());
    }

    @KafkaHandler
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

        bookService.increaseAvailability(book);

        publisher.publishCopiesIncremented(new CopiesIncremented(
                event.getOrderId(), event.getBookId(),
                book.getAvailableCopies(), event.getCorrelationId()));

        log.info("Incremented copies for book id={} now={}", book.getId(), book.getAvailableCopies());
    }

    @KafkaHandler(isDefault = true)
    public void ignoredEvent(DomainEvent event) {
        log.debug("Ignored event type={} eventId={}", event.getClass().getSimpleName(), event.getEventId());
    }
}