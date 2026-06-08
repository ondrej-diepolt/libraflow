package cz.cvut.fel.nss.libraflow.common.events;

import java.util.UUID;

/**
 * OrderService -> CatalogService. Book return (UC-03) or compensating rollback (alt flow B).
 */
public class BookReturned extends DomainEvent {
    private Long orderId;
    private Long bookId;
    private Long userId;
    private boolean compensation;

    public BookReturned() { super(); }

    public BookReturned(Long orderId, Long bookId, Long userId, boolean compensation, UUID correlationId) {
        super(correlationId);
        this.orderId = orderId;
        this.bookId = bookId;
        this.userId = userId;
        this.compensation = compensation;
    }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public boolean isCompensation() { return compensation; }
    public void setCompensation(boolean compensation) { this.compensation = compensation; }
}
