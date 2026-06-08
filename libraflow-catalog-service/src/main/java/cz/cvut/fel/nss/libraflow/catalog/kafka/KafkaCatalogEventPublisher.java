package cz.cvut.fel.nss.libraflow.catalog.kafka;

import cz.cvut.fel.nss.libraflow.common.events.*;
import cz.cvut.fel.nss.libraflow.common.kafka.KafkaTopics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Concrete implementation of {@link CatalogEventPublisher} using Spring Kafka.
 * Publishes catalog-related domain events to the designated Kafka topic.
 */
@Component
public class KafkaCatalogEventPublisher implements CatalogEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaCatalogEventPublisher.class);

    private final KafkaTemplate<String, DomainEvent> kafkaTemplate;

    public KafkaCatalogEventPublisher(KafkaTemplate<String, DomainEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Publishes the CopiesDecremented event.
     * Uses orderId as the Kafka message key to ensure ordered processing per order.
     */
    @Override
    public void publishCopiesDecremented(CopiesDecremented event) {
        log.debug("Publishing CopiesDecremented orderId={}", event.getOrderId());
        kafkaTemplate.send(KafkaTopics.CATALOG, String.valueOf(event.getOrderId()), event);
    }

    /**
     * Publishes the CopiesIncremented event.
     * Uses orderId as the Kafka message key.
     */
    @Override
    public void publishCopiesIncremented(CopiesIncremented event) {
        log.debug("Publishing CopiesIncremented orderId={}", event.getOrderId());
        kafkaTemplate.send(KafkaTopics.CATALOG, String.valueOf(event.getOrderId()), event);
    }

    /**
     * Publishes the BookUnavailable event.
     * Uses orderId as the Kafka message key.
     */
    @Override
    public void publishBookUnavailable(BookUnavailable event) {
        log.debug("Publishing BookUnavailable orderId={}", event.getOrderId());
        kafkaTemplate.send(KafkaTopics.CATALOG, String.valueOf(event.getOrderId()), event);
    }

    /**
     * Publishes the BookDeleted event.
     * Uses bookId as the Kafka message key to ensure ordered processing per book.
     */
    @Override
    public void publishBookDeleted(BookDeleted event) {
        log.debug("Publishing BookDeleted bookId={}", event.getBookId());
        kafkaTemplate.send(KafkaTopics.CATALOG, String.valueOf(event.getBookId()), event);
    }
}