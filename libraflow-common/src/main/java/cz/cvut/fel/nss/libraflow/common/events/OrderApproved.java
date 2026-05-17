package cz.cvut.fel.nss.libraflow.common.events;

import java.util.UUID;

/**
 * OrderService → NotificationService.
 * Výpůjčka schválena – CatalogService úspěšně dekrementoval kopie.
 */
public class OrderApproved extends DomainEvent{
    private Long orderId;
    private Long userId;
    private String bookTitle;

    public OrderApproved() { super(); }

    public OrderApproved(Long orderId, Long userId, String bookTitle, UUID correlationId) {
        super(correlationId);
        this.orderId = orderId;
        this.userId = userId;
        this.bookTitle = bookTitle;
    }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }
}
