package cz.cvut.fel.nss.libraflow.order.kafka;

import cz.cvut.fel.nss.libraflow.common.events.*;

/**
 * Contract for publishing order-related domain events.
 * <p>Business code depends on this interface, not on any specific broker.
 * To swap Kafka for another broker, provide a new implementation — no
 * changes to service or scheduler code are needed.</p>
 */
public interface OrderEventPublisher {

    /**
     * Publishes an event signalling that a borrow request has been initiated (Saga step 1).
     *
     * @param event the event to publish
     */
    void publishBookBorrowRequested(BookBorrowRequested event);

    /**
     * Publishes an event signalling that a book has been returned.
     *
     * @param event the event to publish
     */
    void publishBookReturned(BookReturned event);

    /**
     * Publishes an event signalling that an order was approved (Saga step 5).
     *
     * @param event the event to publish
     */
    void publishOrderApproved(OrderApproved event);

    /**
     * Publishes an event signalling that an order was rejected (Saga rollback).
     *
     * @param event the event to publish
     */
    void publishOrderRejected(OrderRejected event);

    /**
     * Publishes a reminder event when a borrow due date is approaching.
     *
     * @param event the event to publish
     */
    void publishDueDateApproaching(DueDateApproaching event);
}
