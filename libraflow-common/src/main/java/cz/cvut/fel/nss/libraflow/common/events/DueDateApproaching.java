package cz.cvut.fel.nss.libraflow.common.events;

import java.time.LocalDate;

/**
 * OrderService Scheduler → NotificationService.
 * Upomínka na blížící se splatnost výpůjčky (UC-06).
 * Publikováno denně v 08:00 pro výpůjčky s dueDate = today + 3 dny.
 */
public class DueDateApproaching extends DomainEvent{
    private Long orderId;
    private Long userId;
    private Long bookId;
    private String bookTitle;
    private LocalDate dueDate;

    public DueDateApproaching() { super(); }

    public DueDateApproaching(Long orderId, Long userId, Long bookId, LocalDate dueDate) {
        super();
        this.orderId = orderId;
        this.userId = userId;
        this.bookId = bookId;
        this.dueDate = dueDate;
    }

    public DueDateApproaching(Long orderId, Long userId, Long bookId, String bookTitle, LocalDate dueDate) {
        super();
        this.orderId = orderId;
        this.userId = userId;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.dueDate = dueDate;
    }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
}
