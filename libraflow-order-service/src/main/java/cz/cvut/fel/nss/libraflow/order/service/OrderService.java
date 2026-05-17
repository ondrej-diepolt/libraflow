package cz.cvut.fel.nss.libraflow.order.service;

import cz.cvut.fel.nss.libraflow.common.dto.OrderCreateDto;
import cz.cvut.fel.nss.libraflow.common.dto.OrderDto;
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
            throw new IllegalStateException("Překročen limit " + MAX_ACTIVE_ORDERS + " aktivních výpůjček");
        }

        // FR-06: žádná výpůjčka po splatnosti
        boolean hasOverdue = orderRepository.existsByUserIdAndStatusAndDueDateBefore(userId, OrderStatus.APPROVED, LocalDate.now());
        if (hasOverdue) {
            throw new IllegalStateException("Nelze půjčit – máte výpůjčku po splatnosti");
        }

        // vytvoření Order ve stavu PENDING – Saga začíná zde
        LocalDate borrowDate = LocalDate.now();
        LocalDate dueDate = borrowDate.plusDays(dto.getBorrowDays());
        Order order = new Order(userId, dto.getBookId(), borrowDate, dueDate);
        order = orderRepository.save(order);

        return toDto(order);
    }

    public OrderDto returnBook(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new IllegalArgumentException("Výpůjčka nenalezena: " + orderId));

        // FR: pouze vlastní výpůjčka
        if (!order.getUserId().equals(userId)) {
            throw new IllegalStateException("Nemůžete vrátit cizí výpůjčku");
        }

        // FR: nelze vrátit už vrácenou
        if (order.getReturnDate() != null) {
            throw new IllegalStateException("Výpůjčka již byla vrácena");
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
                .orElseThrow(() -> new IllegalArgumentException("Výpůjčka nenalezena: " + orderId));
    }

    public List<OrderDto> getOrdersByUser(Long userId) {
        return orderRepository.findByUserId(userId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    private OrderDto toDto(Order o){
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
