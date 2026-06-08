package cz.cvut.fel.nss.libraflow.order.kafka;

import cz.cvut.fel.nss.libraflow.common.events.*;
import cz.cvut.fel.nss.libraflow.common.kafka.KafkaTopics;
import cz.cvut.fel.nss.libraflow.common.model.OrderStatus;
import cz.cvut.fel.nss.libraflow.order.model.Order;
import cz.cvut.fel.nss.libraflow.order.repository.OrderRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Kafka message consumer for processing catalog-related domain events.
 * <p>This component listens to the catalog topic and orchestrates the lifecycle of an order
 * based on the outcomes of book inventory operations. It ensures message processing idempotency
 * by validating current order states before committing any transitions.</p>
 */
@Component
@KafkaListener(topics = KafkaTopics.CATALOG, groupId = "order-service")
public class OrderKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderKafkaConsumer.class);

    private final OrderRepository orderRepository;
    private final OrderEventPublisher publisher;

    /**
     * Constructs a new {@link OrderKafkaConsumer} with required dependencies.
     *
     * @param orderRepository the repository used to fetch and update order states
     * @param publisher       the event publisher used to broadcast subsequent order lifecycle events
     */
    public OrderKafkaConsumer(OrderRepository orderRepository, OrderEventPublisher publisher) {
        this.orderRepository = orderRepository;
        this.publisher = publisher;
    }

    /**
     * Handles {@link CopiesDecremented} events indicating that a book copy has been successfully reserved.
     * <p>Transitions the order status from {@code PENDING} to {@code APPROVED}. If the order is already
     * processed, the duplicate event is ignored to guarantee idempotency. Upon successful transition,
     * an {@link OrderApproved} event is published.</p>
     *
     * @param event the event payload containing reservation details
     */
    @KafkaHandler
    @Transactional
    public void onCopiesDecremented(CopiesDecremented event) {
        log.info("Received CopiesDecremented orderId={} bookId={} corrId={}",
                event.getOrderId(), event.getBookId(), event.getCorrelationId());

        Order order = orderRepository.findById(event.getOrderId()).orElse(null);
        if (order == null) {
            log.warn("Order not found orderId={}", event.getOrderId());
            return;
        }

        if (order.getStatus() != OrderStatus.PENDING) {
            log.warn("Order {} is already in status {} — ignoring duplicate CopiesDecremented",
                    order.getId(), order.getStatus());
            return;
        }

        order.setStatus(OrderStatus.APPROVED);
        orderRepository.save(order);

        publisher.publishOrderApproved(new OrderApproved(
                order.getId(),
                order.getUserId(),
                event.getBookTitle(),
                event.getCorrelationId(),
                order.getBorrowDate(),
                order.getDueDate()));

        log.info("Order APPROVED orderId={} bookTitle={} dueDate={}",
                order.getId(), event.getBookTitle(), order.getDueDate());
    }

    /**
     * Handles {@link BookUnavailable} events indicating that the requested book cannot be borrowed.
     * <p>Transitions the order status from {@code PENDING} to {@code REJECTED}. If the order is already
     * processed, the event is ignored. Upon successful transition, an {@link OrderRejected} event
     * is published to broadcast the failure reason.</p>
     *
     * @param event the event payload containing rejection details
     */
    @KafkaHandler
    @Transactional
    public void onBookUnavailable(BookUnavailable event) {
        log.info("Received BookUnavailable orderId={} reason={} corrId={}",
                event.getOrderId(), event.getReason(), event.getCorrelationId());

        Order order = orderRepository.findById(event.getOrderId()).orElse(null);
        if (order == null) {
            log.warn("Order not found orderId={}", event.getOrderId());
            return;
        }

        if (order.getStatus() != OrderStatus.PENDING) {
            log.warn("Order {} is already in status {} — ignoring late BookUnavailable (reason={})",
                    order.getId(), order.getStatus(), event.getReason());
            return;
        }

        order.setStatus(OrderStatus.REJECTED);
        orderRepository.save(order);

        publisher.publishOrderRejected(new OrderRejected(
                order.getId(), order.getUserId(), event.getReason(), event.getCorrelationId()));

        log.info("Order REJECTED orderId={} reason={}", order.getId(), event.getReason());
    }

    /**
     * Handles {@link CopiesIncremented} events indicating that a catalog rollback has occurred.
     * <p>This method serves primarily as a confirmation log for saga orchestration rollbacks.</p>
     *
     * @param event the event payload containing rollback details
     */
    @KafkaHandler
    @Transactional
    public void onCopiesIncremented(CopiesIncremented event) {
        log.info("Received CopiesIncremented orderId={} corrId={} – rollback confirmed",
                event.getOrderId(), event.getCorrelationId());
    }

    /**
     * Fallback handler for unhandled or explicitly ignored domain events on the catalog topic.
     *
     * @param event the unhandled {@link DomainEvent} instance
     */
    @KafkaHandler(isDefault = true)
    public void ignoredEvent(DomainEvent event) {
        log.debug("Ignored event type={} eventId={}", event.getClass().getSimpleName(), event.getEventId());
    }
}