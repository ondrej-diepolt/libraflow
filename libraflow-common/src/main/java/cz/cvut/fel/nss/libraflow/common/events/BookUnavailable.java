package cz.cvut.fel.nss.libraflow.common.events;

import java.util.UUID;

/**
 * CatalogService → OrderService. Saga step 2 (failure / alt tok A).
 */
public class BookUnavailable extends DomainEvent {
    private Long orderId;
    private Long bookId;
    private String reason;

    public BookUnavailable() { super(); }

    public BookUnavailable(Long orderId, Long bookId, String reason, UUID correlationId) {
        super(correlationId);
        this.orderId = orderId;
        this.bookId = bookId;
        this.reason = reason;
    }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
