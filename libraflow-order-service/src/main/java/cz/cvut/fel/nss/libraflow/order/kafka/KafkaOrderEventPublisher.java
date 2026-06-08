package cz.cvut.fel.nss.libraflow.order.kafka;

import cz.cvut.fel.nss.libraflow.common.events.*;
import cz.cvut.fel.nss.libraflow.common.kafka.KafkaTopics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Kafka-backed implementation of {@link OrderEventPublisher}.
 * <p>This is the only class in order-service that knows about
 * {@link KafkaTemplate} and topic names. All other code depends
 * solely on the {@link OrderEventPublisher} interface.</p>
 */
@Component
public class KafkaOrderEventPublisher implements OrderEventPublisher{

    private static final Logger log = LoggerFactory.getLogger(KafkaOrderEventPublisher.class);

    private final KafkaTemplate<String, DomainEvent> kafkaTemplate;

    public KafkaOrderEventPublisher(KafkaTemplate<String, DomainEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /** {@inheritDoc} */
    @Override
    public void publishBookBorrowRequested(BookBorrowRequested event) {
        log.debug("Publishing BookBorrowRequested orderId={}", event.getOrderId());
        send(KafkaTopics.ORDERS, event.getOrderId(), event);
    }

    /** {@inheritDoc} */
    @Override
    public void publishBookReturned(BookReturned event) {
        log.debug("Publishing BookReturned orderId={} compensation={}",
                event.getOrderId(), event.isCompensation());
        send(KafkaTopics.ORDERS, event.getOrderId(), event);
    }

    /** {@inheritDoc} */
    @Override
    public void publishOrderApproved(OrderApproved event) {
        log.debug("Publishing OrderApproved orderId={}", event.getOrderId());
        send(KafkaTopics.NOTIFICATIONS, event.getOrderId(), event);
    }

    /** {@inheritDoc} */
    @Override
    public void publishOrderRejected(OrderRejected event) {
        log.debug("Publishing OrderRejected orderId={}", event.getOrderId());
        send(KafkaTopics.NOTIFICATIONS, event.getOrderId(), event);
    }

    /** {@inheritDoc} */
    @Override
    public void publishDueDateApproaching(DueDateApproaching event) {
        log.debug("Publishing DueDateApproaching orderId={}", event.getOrderId());
        send(KafkaTopics.NOTIFICATIONS, event.getOrderId(), event);
    }

    /**
     * Sends an event to the given Kafka topic.
     *
     * @param topic   target Kafka topic
     * @param orderId used as the message key for partition affinity
     * @param event   the domain event payload
     */
    private void send(String topic, Long orderId, DomainEvent event) {
        kafkaTemplate.send(topic, String.valueOf(orderId), event);
    }
}
