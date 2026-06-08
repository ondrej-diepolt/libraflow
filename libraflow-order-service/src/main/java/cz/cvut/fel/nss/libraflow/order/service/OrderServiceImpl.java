package cz.cvut.fel.nss.libraflow.order.service;

import cz.cvut.fel.nss.libraflow.common.dto.OrderCreateDto;
import cz.cvut.fel.nss.libraflow.common.dto.OrderDto;
import cz.cvut.fel.nss.libraflow.common.events.BookBorrowRequested;
import cz.cvut.fel.nss.libraflow.common.events.BookReturned;
import cz.cvut.fel.nss.libraflow.common.exception.ConflictException;
import cz.cvut.fel.nss.libraflow.common.exception.ForbiddenException;
import cz.cvut.fel.nss.libraflow.common.exception.NotFoundException;
import cz.cvut.fel.nss.libraflow.common.exception.UnprocessableEntityException;
import cz.cvut.fel.nss.libraflow.common.model.OrderStatus;
import cz.cvut.fel.nss.libraflow.order.kafka.OrderEventPublisher;
import cz.cvut.fel.nss.libraflow.order.mapper.OrderMapper;
import cz.cvut.fel.nss.libraflow.order.model.Order;
import cz.cvut.fel.nss.libraflow.order.repository.OrderRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * Default implementation of {@link OrderService}.
 * <p>Orchestrates the repository, mapper and event publisher.
 * All entity construction is delegated to {@link OrderMapper};
 * no {@code new Order(...)} calls appear here.</p>
 */
@Service
@Transactional
public class OrderServiceImpl implements OrderService{
    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);
    private static final int MAX_ACTIVE_ORDERS = 5;

    private final OrderRepository orderRepository;
    private final OrderEventPublisher publisher;
    private final OrderMapper orderMapper;

    public OrderServiceImpl(OrderRepository orderRepository, OrderEventPublisher publisher, OrderMapper orderMapper) {
        this.orderRepository = orderRepository;
        this.publisher = publisher;
        this.orderMapper = orderMapper;
    }


    /**
     * {@inheritDoc}
     * <p>Enforces FR-05 (max 5 active orders) and FR-06 (no overdue loans)
     * before creating the order. Publishes a {@code BookBorrowRequested} event
     * to start the Saga.</p>
     */
    @Override
    public OrderDto createOrder(Long userId, OrderCreateDto dto) {
        // FR-05: max 5 active borrows
        long activeCount = orderRepository.countByUserIdAndStatus(userId, OrderStatus.APPROVED)
                + orderRepository.countByUserIdAndStatus(userId, OrderStatus.PENDING);

        if (activeCount >= MAX_ACTIVE_ORDERS) {
            throw new UnprocessableEntityException(
                    "Borrow limit reached: max " + MAX_ACTIVE_ORDERS + " active orders allowed");
        }

        // FR-06: no borrow when an overdue loan exists
        boolean hasOverdue = orderRepository.existsByUserIdAndStatusAndDueDateBefore(
                userId, OrderStatus.APPROVED, LocalDate.now());
        if (hasOverdue) {
            throw new UnprocessableEntityException("Cannot borrow: you have an overdue loan");
        }

        // Entity construction delegated to mapper
        Order order = orderMapper.toEntity(userId, dto, LocalDate.now());
        order = orderRepository.save(order);

        log.info("Created PENDING order id={} userId={} bookId={}",
                order.getId(), userId, dto.getBookId());

        publisher.publishBookBorrowRequested(
                new BookBorrowRequested(order.getId(), dto.getBookId(), userId));

        return orderMapper.toDto(order);
    }

    /** {@inheritDoc} */
    @Override
    public OrderDto returnBook(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found: " + orderId));

        // Only the owner may return the order
        if (!order.getUserId().equals(userId)) {
            throw new ForbiddenException("Cannot return someone else's order");
        }

        // Guard against double-return
        if (order.getReturnDate() != null) {
            throw new ConflictException("Order already returned");
        }

        order.setReturnDate(LocalDate.now());
        order.setStatus(OrderStatus.RETURNED);
        order = orderRepository.save(order);

        log.info("Order id={} returned by userId={}", orderId, userId);

        publisher.publishBookReturned(
                new BookReturned(order.getId(), order.getBookId(), userId, false, null));

        return orderMapper.toDto(order);
    }

    /** {@inheritDoc} */
    @Override
    public List<OrderDto> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(orderMapper::toDto)
                .toList();
    }

    /** {@inheritDoc} */
    @Override
    public List<OrderDto> getOrdersByUser(Long userId) {
        return orderRepository.findByUserId(userId)
                .stream()
                .map(orderMapper::toDto)
                .toList();
    }

    /** {@inheritDoc} */
    @Override
    public OrderDto getById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found: " + orderId));
        return orderMapper.toDto(order);
    }
}
