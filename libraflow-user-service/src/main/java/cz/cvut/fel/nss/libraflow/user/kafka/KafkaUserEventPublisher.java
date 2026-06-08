package cz.cvut.fel.nss.libraflow.user.kafka;

import cz.cvut.fel.nss.libraflow.common.events.DomainEvent;
import cz.cvut.fel.nss.libraflow.common.events.UserRegistered;
import cz.cvut.fel.nss.libraflow.common.kafka.KafkaTopics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Kafka implementation of {@link UserEventPublisher}. The only component in the
 * user service that is aware of Kafka as the transport.
 */
@Component
public class KafkaUserEventPublisher implements UserEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaUserEventPublisher.class);

    private final KafkaTemplate<String, DomainEvent> kafkaTemplate;

    public KafkaUserEventPublisher(KafkaTemplate<String, DomainEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void publishUserRegistered(UserRegistered event) {
        log.info("Publishing UserRegistered to topic {} eventId={}", KafkaTopics.USERS, event.getEventId());
        kafkaTemplate.send(KafkaTopics.USERS, String.valueOf(event.getUserId()), event);
    }
}