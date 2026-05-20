package cz.cvut.fel.nss.libraflow.notification.kafka;

import cz.cvut.fel.nss.libraflow.common.events.DueDateApproaching;
import cz.cvut.fel.nss.libraflow.common.events.OrderApproved;
import cz.cvut.fel.nss.libraflow.common.events.OrderRejected;
import cz.cvut.fel.nss.libraflow.common.events.UserRegistered;
import cz.cvut.fel.nss.libraflow.common.kafka.KafkaTopics;
import cz.cvut.fel.nss.libraflow.notification.service.IdempotencyTracker;
import cz.cvut.fel.nss.libraflow.notification.service.MockEmailSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(NotificationKafkaConsumer.class);

    private final MockEmailSender emailSender;
    private final IdempotencyTracker idempotencyTracker;

    public NotificationKafkaConsumer(MockEmailSender emailSender,
                                     IdempotencyTracker idempotencyTracker) {
        this.emailSender = emailSender;
        this.idempotencyTracker = idempotencyTracker;
    }

    @KafkaListener(topics = KafkaTopics.NOTIFICATIONS, groupId = "notification-service-approved",
            containerFactory = "orderApprovedListenerFactory")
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

    @KafkaListener(topics = KafkaTopics.NOTIFICATIONS, groupId = "notification-service-rejected",
            containerFactory = "orderRejectedListenerFactory")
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

    @KafkaListener(topics = KafkaTopics.NOTIFICATIONS, groupId = "notification-service-reminder",
            containerFactory = "dueDateApproachingListenerFactory")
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

    @KafkaListener(topics = KafkaTopics.USERS, groupId = "notification-service-welcome",
            containerFactory = "userRegisteredListenerFactory")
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
}
