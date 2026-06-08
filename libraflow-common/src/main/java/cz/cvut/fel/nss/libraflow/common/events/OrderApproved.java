package cz.cvut.fel.nss.libraflow.common.events;

import java.time.LocalDate;
import java.util.UUID;

/**
 * OrderService -> NotificationService.
 * Borrow approved - CatalogService successfully decremented the copies.
 */
public class OrderApproved extends DomainEvent {
    private Long orderId;
    private Long userId;
    private String bookTitle;
    private LocalDate borrowDate;
    private LocalDate dueDate;

    public OrderApproved() { super(); }

    public OrderApproved(Long orderId, Long userId, String bookTitle, UUID correlationId) {
        super(correlationId);
        this.orderId = orderId;
        this.userId = userId;
        this.bookTitle = bookTitle;
    }

    /** Full constructor - includes borrowDate and dueDate for the notification. */
    public OrderApproved(Long orderId, Long userId, String bookTitle,
                         UUID correlationId, LocalDate borrowDate, LocalDate dueDate) {
        super(correlationId);
        this.orderId = orderId;
        this.userId = userId;
        this.bookTitle = bookTitle;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
    }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    public LocalDate getBorrowDate() { return borrowDate; }
    public void setBorrowDate(LocalDate borrowDate) { this.borrowDate = borrowDate; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
}