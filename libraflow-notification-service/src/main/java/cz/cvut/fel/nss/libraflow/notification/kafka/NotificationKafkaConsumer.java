package cz.cvut.fel.nss.libraflow.notification.kafka;

import cz.cvut.fel.nss.libraflow.common.events.*;
import cz.cvut.fel.nss.libraflow.common.kafka.KafkaTopics;
import cz.cvut.fel.nss.libraflow.notification.service.EmailSender;
import cz.cvut.fel.nss.libraflow.notification.service.IdempotencyTracker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Kafka consumer that translates domain events into email notifications.
 * <p>Depends on {@link EmailSender} (interface), not on any concrete
 * implementation, so the email backend can be swapped without touching
 * this class.</p>
 */
@Component
@KafkaListener(topics = {KafkaTopics.NOTIFICATIONS, KafkaTopics.USERS}, groupId = "notification-service")
public class NotificationKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(NotificationKafkaConsumer.class);

    private final EmailSender emailSender;
    private final IdempotencyTracker idempotencyTracker;

    public NotificationKafkaConsumer(EmailSender emailSender,
                                     IdempotencyTracker idempotencyTracker) {
        this.emailSender = emailSender;
        this.idempotencyTracker = idempotencyTracker;
    }

    /**
     * Sends a confirmation email when a borrow order is approved (Saga step 5).
     *
     * @param event the approval event
     */
    @KafkaHandler
    public void onOrderApproved(OrderApproved event) {
        if (!idempotencyTracker.markIfFirst(event.getEventId())) {
            log.debug("Skipping duplicate eventId={}", event.getEventId());
            return;
        }
        log.info("Sending OrderApproved notification orderId={} userId={}",
                event.getOrderId(), event.getUserId());
        String body = """
                Hello,

                Your book borrow request has been APPROVED.

                Order ID: %d
                Book: %s
                Borrowed on: %s
                Due date: %s

                Please return the book by the due date.

                — LibraFlow Library
                """.formatted(event.getOrderId(), event.getBookTitle(),
                event.getBorrowDate(), event.getDueDate());
        emailSender.send("user-" + event.getUserId() + "@libraflow.cz",
                "Book Borrow Approved: " + event.getBookTitle(), body);
    }

    /**
     * Sends a rejection email when a borrow order is rejected (Saga rollback).
     *
     * @param event the rejection event
     */
    @KafkaHandler
    public void onOrderRejected(OrderRejected event) {
        if (!idempotencyTracker.markIfFirst(event.getEventId())) return;
        log.info("Sending OrderRejected notification orderId={}", event.getOrderId());
        String body = """
                Hello,

                Unfortunately, your book borrow request was REJECTED.

                Order ID: %d
                Reason: %s

                You can try again later.

                — LibraFlow Library
                """.formatted(event.getOrderId(), event.getReason());
        emailSender.send("user-" + event.getUserId() + "@libraflow.cz",
                "Book Borrow Rejected", body);
    }

    /**
     * Sends a reminder email when a borrow due date is approaching.
     *
     * @param event the due-date reminder event
     */
    @KafkaHandler
    public void onDueDateApproaching(DueDateApproaching event) {
        if (!idempotencyTracker.markIfFirst(event.getEventId())) return;
        log.info("Sending due date reminder orderId={}", event.getOrderId());
        String body = """
                Hello,

                Reminder: your borrowed book is due soon.

                Order ID: %d
                Book: %s
                Due date: %s

                Please return it on time to avoid penalties.

                — LibraFlow Library
                """.formatted(event.getOrderId(), event.getBookTitle(), event.getDueDate());
        emailSender.send("user-" + event.getUserId() + "@libraflow.cz",
                "Reminder: Book due soon", body);
    }

    /**
     * Sends a welcome email when a new user registers.
     *
     * @param event the user-registered event
     */
    @KafkaHandler
    public void onUserRegistered(UserRegistered event) {
        if (!idempotencyTracker.markIfFirst(event.getEventId())) return;
        log.info("Sending welcome email to userId={} email={}", event.getUserId(), event.getEmail());
        String body = """
                Hello %s %s,

                Welcome to LibraFlow! Your account has been created.

                Username: %s
                Email: %s

                You can now log in and start borrowing books.

                — LibraFlow Library
                """.formatted(event.getFirstName(), event.getLastName(),
                event.getUsername(), event.getEmail());
        emailSender.send(event.getEmail(), "Welcome to LibraFlow", body);
    }

    /**
     * Default handler that silently discards unrecognised event types.
     *
     * @param event the unrecognised domain event
     */
    @KafkaHandler(isDefault = true)
    public void ignoredEvent(DomainEvent event) {
        log.debug("Ignored event type={} eventId={}", event.getClass().getSimpleName(), event.getEventId());
    }
}