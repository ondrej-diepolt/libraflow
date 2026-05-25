package cz.cvut.fel.nss.libraflow.user.kafka;

import cz.cvut.fel.nss.libraflow.common.events.DomainEvent;
import cz.cvut.fel.nss.libraflow.common.events.UserRegistered;
import cz.cvut.fel.nss.libraflow.common.kafka.KafkaTopics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class UserEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(UserEventPublisher.class);

    private final KafkaTemplate<String, DomainEvent> kafkaTemplate;

    public UserEventPublisher(KafkaTemplate<String, DomainEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishUserRegistered(UserRegistered event) {
        log.info("Publishing UserRegistered event to topic {} eventId={}",
                KafkaTopics.USERS, event.getEventId());
        kafkaTemplate.send(KafkaTopics.USERS, String.valueOf(event.getUserId()), event);
    }
}