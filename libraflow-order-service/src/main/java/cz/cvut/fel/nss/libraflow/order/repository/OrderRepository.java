package cz.cvut.fel.nss.libraflow.order.repository;

import cz.cvut.fel.nss.libraflow.common.model.OrderStatus;
import cz.cvut.fel.nss.libraflow.order.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository interface for managing {@link Order} entities.
 * <p>Provides standard CRUD operations inherited from {@link JpaRepository} along with
 * custom finder methods, existence checks, and specific query routines used for
 * tracking user loan limits, overdue items, and scheduler-driven notifications.</p>
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Counts the total number of orders for a specific user that match the given lifecycle status.
     * <p>Typically used to enforce active borrow limits per user.</p>
     *
     * @param userId the ID of the user
     * @param status the {@link OrderStatus} to filter by
     * @return the total count of matching orders
     */
    long countByUserIdAndStatus(Long userId, OrderStatus status);

    /**
     * Checks if a user has at least one order in a specific status with a due date prior to the given date.
     * <p>Typically used to determine if a user should be blocked from making new requests due to outstanding overdue books.</p>
     *
     * @param userId the ID of the user
     * @param status the {@link OrderStatus} to filter by
     * @param date   the threshold date to check against (exclusive)
     * @return {@code true} if an overdue order exists, {@code false} otherwise
     */
    boolean existsByUserIdAndStatusAndDueDateBefore(Long userId, OrderStatus status, LocalDate date);

    /**
     * Finds all orders that are due on a specific date and have not been returned yet.
     *
     * @param dueDate the target deadline date
     * @return a {@link List} of unreturned orders matching the due date
     */
    List<Order> findByDueDateAndReturnDateIsNull(LocalDate dueDate);

    /**
     * Finds all orders placed by a specific user.
     *
     * @param userId the ID of the user
     * @return a {@link List} of all orders belonging to the user
     */
    List<Order> findByUserId(Long userId);

    /**
     * Fetches approved orders that are approaching their due date and have not yet been returned.
     * <p>This method supports the UC-06 scheduler routine to flag upcoming deadlines for notification purposes.</p>
     *
     * @param targetDate the specific future due date to look for
     * @return a {@link List} of approved, active orders due on the target date
     */
    @Query("SELECT o FROM Order o WHERE o.dueDate = :targetDate AND o.returnDate IS NULL AND o.status = 'APPROVED'")
    List<Order> findUpcomingDueDates(@Param("targetDate") LocalDate targetDate);
}
