package cz.cvut.fel.nss.libraflow.order.kafka;

import cz.cvut.fel.nss.libraflow.common.events.*;
import cz.cvut.fel.nss.libraflow.common.kafka.KafkaTopics;
import cz.cvut.fel.nss.libraflow.common.model.OrderStatus;
import cz.cvut.fel.nss.libraflow.order.model.Order;
import cz.cvut.fel.nss.libraflow.order.repository.OrderRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderKafkaConsumer.class);

    private final OrderRepository orderRepository;
    private final OrderEventPublisher publisher;

    public OrderKafkaConsumer(OrderRepository orderRepository, OrderEventPublisher publisher) {
        this.orderRepository = orderRepository;
        this.publisher = publisher;
    }

    /**
     * Saga krok 3: CatalogService dekrementoval kopie → schval výpůjčku.
     */
    @KafkaListener(topics = KafkaTopics.CATALOG, groupId = "order-service-copies-decremented",
            containerFactory = "copiesDecrementedListenerFactory")
    @Transactional
    public void onCopiesDecremented(CopiesDecremented event) {
        log.info("Received CopiesDecremented orderId={} bookId={} corrId={}",
                event.getOrderId(), event.getBookId(), event.getCorrelationId());

        Order order = orderRepository.findById(event.getOrderId()).orElse(null);
        if (order == null) {
            log.warn("Order not found orderId={}", event.getOrderId());
            return;
        }

        // IDEMPOTENCY GUARD: prechod iba z PENDING → APPROVED
        if (order.getStatus() != OrderStatus.PENDING) {
            log.warn("Order {} is already in status {} — ignoring duplicate CopiesDecremented",
                    order.getId(), order.getStatus());
            return;
        }

        order.setStatus(OrderStatus.APPROVED);
        orderRepository.save(order);

        // FIX: plný konštruktor s bookTitle, borrowDate, dueDate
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
     * Saga rollback tok A: kniha nedostupná → zamítni výpůjčku.
     */
    @KafkaListener(topics = KafkaTopics.CATALOG, groupId = "order-service-book-unavailable",
            containerFactory = "bookUnavailableListenerFactory")
    @Transactional
    public void onBookUnavailable(BookUnavailable event) {
        log.info("Received BookUnavailable orderId={} reason={} corrId={}",
                event.getOrderId(), event.getReason(), event.getCorrelationId());

        Order order = orderRepository.findById(event.getOrderId()).orElse(null);
        if (order == null) {
            log.warn("Order not found orderId={}", event.getOrderId());
            return;
        }

        // IDEMPOTENCY GUARD: prechod iba z PENDING → REJECTED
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
     * Saga rollback tok B: CatalogService potvrdil rollback kopií.
     */
    @KafkaListener(topics = KafkaTopics.CATALOG, groupId = "order-service-copies-incremented",
            containerFactory = "copiesIncrementedListenerFactory")
    @Transactional
    public void onCopiesIncremented(CopiesIncremented event) {
        log.info("Received CopiesIncremented orderId={} corrId={} – rollback confirmed",
                event.getOrderId(), event.getCorrelationId());
        // rollback tok B – kopie jsou obnoveny, order je již REJECTED
    }
}