package cz.cvut.fel.nss.libraflow.order.repository;

import cz.cvut.fel.nss.libraflow.common.model.OrderStatus;
import cz.cvut.fel.nss.libraflow.order.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Spočítá počet objednávek konkrétního uživatele podle zadaného statusu.
     */
    long countByUserIdAndStatus(Long userId, OrderStatus status);

    /**
     * Ověří, zda uživatel má alespoň jednu objednávku
     * v daném statusu, jejíž datum vrácení již vypršelo.
     */
    boolean existsByUserIdAndStatusAndDueDateBefore(Long userId, OrderStatus status, LocalDate date);

    /**
     * Vrátí všechny objednávky, které mají daný termín vrácení
     * a zatím nebyly vráceny.
     */
    List<Order> findByDueDateAndReturnDateIsNull(LocalDate dueDate);

    /**
     * Vrátí všechny objednávky konkrétního uživatele.
     */
    List<Order> findByUserId(Long userId);

    // UC-06: Scheduler – výpůjčky blížící se splatnosti
    @Query("SELECT o FROM Order o WHERE o.dueDate = :targetDate AND o.returnDate IS NULL AND o.status = 'APPROVED'")
    List<Order> findUpcomingDueDates(@Param("targetDate") LocalDate targetDate);
}
