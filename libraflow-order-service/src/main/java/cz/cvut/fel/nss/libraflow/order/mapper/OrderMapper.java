package cz.cvut.fel.nss.libraflow.order.mapper;

import cz.cvut.fel.nss.libraflow.common.dto.OrderCreateDto;
import cz.cvut.fel.nss.libraflow.common.dto.OrderDto;
import cz.cvut.fel.nss.libraflow.order.model.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Mapper responsible for converting between {@link Order} entities and DTOs.
 * <p>All entity construction from DTOs and all entity-to-DTO conversions
 * must go through this class. Service and controller layers must not build
 * entities or DTOs manually.</p>
 */
@Component
public class OrderMapper {
    /**
     * Builds a new {@link Order} entity for a borrow request in PENDING state.
     *
     * @param userId     ID of the user placing the order
     * @param dto        order creation payload
     * @param borrowDate the date the borrow starts
     * @return a new, unsaved Order entity
     */
    public Order toEntity(Long userId, OrderCreateDto dto, LocalDate borrowDate) {
        LocalDate dueDate = borrowDate.plusDays(dto.getBorrowDays());
        return new Order(userId, dto.getBookId(), borrowDate, dueDate);
    }

    /**
     * Converts an {@link Order} entity to its API representation.
     *
     * @param order the entity to convert
     * @return populated {@link OrderDto}
     */
    public OrderDto toDto(Order order) {
        OrderDto dto = new OrderDto();
        dto.setId(order.getId());
        dto.setUserId(order.getUserId());
        dto.setBookId(order.getBookId());
        dto.setBorrowDate(order.getBorrowDate());
        dto.setDueDate(order.getDueDate());
        dto.setReturnDate(order.getReturnDate());
        dto.setStatus(order.getStatus());
        return dto;
    }
}
