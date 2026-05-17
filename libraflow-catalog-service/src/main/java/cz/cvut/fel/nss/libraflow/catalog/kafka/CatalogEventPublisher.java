package cz.cvut.fel.nss.libraflow.catalog.kafka;

import cz.cvut.fel.nss.libraflow.common.events.BookDeleted;
import cz.cvut.fel.nss.libraflow.common.events.BookUnavailable;
import cz.cvut.fel.nss.libraflow.common.events.CopiesDecremented;
import cz.cvut.fel.nss.libraflow.common.events.CopiesIncremented;
import cz.cvut.fel.nss.libraflow.common.kafka.KafkaTopics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class CatalogEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(CatalogEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public CatalogEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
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
