package cz.cvut.fel.nss.libraflow.order.service;

import cz.cvut.fel.nss.libraflow.common.dto.OrderCreateDto;
import cz.cvut.fel.nss.libraflow.common.dto.OrderDto;

import java.util.List;

/**
 * Contract for order (borrow) operations.
 * <p>All methods return DTOs — entities must not leak beyond the service layer.</p>
 */
public interface OrderService {
    /**
     * Creates a new borrow order in PENDING state and initiates the Saga.
     *
     * @param userId ID of the authenticated user placing the order
     * @param dto    order creation payload
     * @return the created order as a DTO
     */
    OrderDto createOrder(Long userId, OrderCreateDto dto);

    /**
     * Marks an order as returned and publishes a {@code BookReturned} event.
     *
     * @param orderId ID of the order to return
     * @param userId  ID of the authenticated user (must own the order)
     * @return the updated order as a DTO
     */
    OrderDto returnBook(Long orderId, Long userId);

    /**
     * Returns all orders in the system (admin use).
     *
     * @return list of all orders as DTOs
     */
    List<OrderDto> getAllOrders();

    /**
     * Returns all orders belonging to a specific user.
     *
     * @param userId ID of the user
     * @return list of the user's orders as DTOs
     */
    List<OrderDto> getOrdersByUser(Long userId);

    /**
     * Returns a single order by its ID.
     *
     * @param orderId ID of the order
     * @return the order as a DTO
     */
    OrderDto getById(Long orderId);
}
