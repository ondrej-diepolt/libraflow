package cz.cvut.fel.nss.libraflow.user.kafka;

import cz.cvut.fel.nss.libraflow.common.events.UserRegistered;

/**
 * Contract for publishing user-related domain events. Business code depends on
 * this interface, not on the messaging technology; swapping Kafka means providing
 * a different implementation only.
 */
public interface UserEventPublisher {
    void publishUserRegistered(UserRegistered event);
}