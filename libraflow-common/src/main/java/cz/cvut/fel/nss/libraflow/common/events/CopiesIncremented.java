package cz.cvut.fel.nss.libraflow.common.events;

import java.util.UUID;

/**
 * CatalogService -> OrderService. Book return / compensating Saga rollback.
 */
public class CopiesIncremented extends DomainEvent {
    private Long orderId;
    private Long bookId;
    private Integer availableCopies;

    public CopiesIncremented() { super(); }

    public CopiesIncremented(Long orderId, Long bookId, Integer availableCopies, UUID correlationId) {
        super(correlationId);
        this.orderId = orderId;
        this.bookId = bookId;
        this.availableCopies = availableCopies;
    }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }
    public Integer getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(Integer availableCopies) { this.availableCopies = availableCopies; }
}
