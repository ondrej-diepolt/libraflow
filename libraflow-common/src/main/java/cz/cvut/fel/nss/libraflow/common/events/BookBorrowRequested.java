package cz.cvut.fel.nss.libraflow.common.events;

import java.util.UUID;

/**
 * OrderService → CatalogService. Saga step 1 (start).
 */
public class BookBorrowRequested extends DomainEvent {
    private Long orderId;
    private Long bookId;
    private Long userId;

    public BookBorrowRequested() { super(); }

    public BookBorrowRequested(Long orderId, Long bookId, Long userId) {
        super();
        this.orderId = orderId;
        this.bookId = bookId;
        this.userId = userId;
        setCorrelationId(UUID.randomUUID());
    }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
}
