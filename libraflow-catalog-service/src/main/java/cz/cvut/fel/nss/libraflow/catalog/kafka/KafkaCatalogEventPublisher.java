package cz.cvut.fel.nss.libraflow.catalog.kafka;

import cz.cvut.fel.nss.libraflow.common.events.*;
import cz.cvut.fel.nss.libraflow.common.kafka.KafkaTopics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaCatalogEventPublisher implements CatalogEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaCatalogEventPublisher.class);

    private final KafkaTemplate<String, DomainEvent> kafkaTemplate;

    public KafkaCatalogEventPublisher(KafkaTemplate<String, DomainEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishCopiesDecremented(CopiesDecremented event) {
        log.debug("Publishing CopiesDecremented orderId={}", event.getOrderId());
        kafkaTemplate.send(KafkaTopics.CATALOG, String.valueOf(event.getOrderId()), event);
    }

    public void publishCopiesIncremented(CopiesIncremented event) {
        log.debug("Publishing CopiesIncremented orderId={}", event.getOrderId());
        kafkaTemplate.send(KafkaTopics.CATALOG, String.valueOf(event.getOrderId()), event);
    }

    public void publishBookUnavailable(BookUnavailable event) {
        log.debug("Publishing BookUnavailable orderId={}", event.getOrderId());
        kafkaTemplate.send(KafkaTopics.CATALOG, String.valueOf(event.getOrderId()), event);
    }

    public void publishBookDeleted(BookDeleted event) {
        log.debug("Publishing BookDeleted bookId={}", event.getBookId());
        kafkaTemplate.send(KafkaTopics.CATALOG, String.valueOf(event.getBookId()), event);
    }
}