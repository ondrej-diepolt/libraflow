package cz.cvut.fel.nss.libraflow.order.kafka;

import cz.cvut.fel.nss.libraflow.common.events.BookBorrowRequested;
import cz.cvut.fel.nss.libraflow.common.events.BookReturned;
import cz.cvut.fel.nss.libraflow.common.events.OrderApproved;
import cz.cvut.fel.nss.libraflow.common.events.OrderRejected;
import cz.cvut.fel.nss.libraflow.common.events.DueDateApproaching;
import cz.cvut.fel.nss.libraflow.common.kafka.KafkaTopics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class OrderEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(OrderEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public OrderEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    // Saga krok 1: výpůjčka zahájena
    public void publishBookBorrowRequested(BookBorrowRequested event) {
        log.debug("Publishing BookBorrowRequested orderId={}", event.getOrderId());
        kafkaTemplate.send(KafkaTopics.ORDERS, String.valueOf(event.getOrderId()), event);
    }

    // UC-03: vrácení knihy / Saga rollback tok B
    public void publishBookReturned(BookReturned event) {
        log.debug("Publishing BookReturned orderId={} compensation={}",
                event.getOrderId(), event.isCompensation());
        kafkaTemplate.send(KafkaTopics.ORDERS, String.valueOf(event.getOrderId()), event);
    }

    // Saga krok 5: výpůjčka schválena → notifikace
    public void publishOrderApproved(OrderApproved event) {
        log.debug("Publishing OrderApproved orderId={}", event.getOrderId());
        kafkaTemplate.send(KafkaTopics.NOTIFICATIONS, String.valueOf(event.getOrderId()), event);
    }

    // Saga rollback: výpůjčka zamítnuta → notifikace
    public void publishOrderRejected(OrderRejected event) {
        log.debug("Publishing OrderRejected orderId={}", event.getOrderId());
        kafkaTemplate.send(KafkaTopics.NOTIFICATIONS, String.valueOf(event.getOrderId()), event);
    }

    public void publishDueDateApproaching(DueDateApproaching event) {
        log.debug("Publishing DueDateApproaching orderId={}", event.getOrderId());
        kafkaTemplate.send(KafkaTopics.NOTIFICATIONS, String.valueOf(event.getOrderId()), event);
    }
}
