package cz.cvut.fel.nss.libraflow.order.service;

import cz.cvut.fel.nss.libraflow.common.dto.OrderCreateDto;
import cz.cvut.fel.nss.libraflow.common.dto.OrderDto;
import cz.cvut.fel.nss.libraflow.common.exception.ConflictException;
import cz.cvut.fel.nss.libraflow.common.exception.ForbiddenException;
import cz.cvut.fel.nss.libraflow.common.exception.NotFoundException;
import cz.cvut.fel.nss.libraflow.common.exception.UnprocessableEntityException;
import cz.cvut.fel.nss.libraflow.common.model.OrderStatus;
import cz.cvut.fel.nss.libraflow.order.model.Order;
import cz.cvut.fel.nss.libraflow.order.repository.OrderRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class OrderService {

    private static final int MAX_ACTIVE_ORDERS = 5;

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public OrderDto createOrder(Long userId, OrderCreateDto dto) {
        // FR-05: max 5 aktivních výpůjček
        long activeCount = orderRepository.countByUserIdAndStatus(userId, OrderStatus.APPROVED);
        if (activeCount >= MAX_ACTIVE_ORDERS) {
            throw new UnprocessableEntityException("Borrow limit reached: max " + MAX_ACTIVE_ORDERS + " active orders allowed");
        }

        // FR-06: žádná výpůjčka po splatnosti
        boolean hasOverdue = orderRepository.existsByUserIdAndStatusAndDueDateBefore(userId, OrderStatus.APPROVED, LocalDate.now());
        if (hasOverdue) {
            throw new UnprocessableEntityException("Cannot borrow: you have an overdue loan");
        }

        // vytvoření Order ve stavu PENDING – Saga začíná zde
        LocalDate borrowDate = LocalDate.now();
        LocalDate dueDate = borrowDate.plusDays(dto.getBorrowDays());
        Order order = new Order(userId, dto.getBookId(), borrowDate, dueDate);
        order = orderRepository.save(order);

        return toDto(order);
    }

    public OrderDto returnBook(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new NotFoundException("Order not found: " + orderId));

        // FR: pouze vlastní výpůjčka
        if (!order.getUserId().equals(userId)) {
            throw new ForbiddenException("Cannot return someone else's order");
        }

        // FR: nelze vrátit už vrácenou
        if (order.getReturnDate() != null) {
            throw new ConflictException("Order already returned");
        }

        order.setReturnDate(LocalDate.now());
        order.setStatus(OrderStatus.RETURNED);
        order = orderRepository.save(order);

        return toDto(order);
    }

    public List<OrderDto> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    public Order findById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found: " + orderId));
    }

    public List<OrderDto> getOrdersByUser(Long userId) {
        return orderRepository.findByUserId(userId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    public OrderDto toDto(Order o){
        OrderDto dto = new OrderDto();
        dto.setId(o.getId());
        dto.setBookId(o.getBookId());
        dto.setBorrowDate(o.getBorrowDate());
        dto.setStatus(o.getStatus());
        dto.setDueDate(o.getDueDate());
        dto.setReturnDate(o.getReturnDate());
        dto.setUserId(o.getUserId());
        return dto;
    }
}
