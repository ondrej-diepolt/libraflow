package cz.cvut.fel.nss.libraflow.common.events;

import java.util.UUID;

/**
 * CatalogService -> OrderService. Saga step 2 (success).
 */
public class CopiesDecremented extends DomainEvent {
    private Long orderId;
    private Long bookId;
    private String bookTitle;
    private Integer remainingCopies;

    public CopiesDecremented() { super(); }

    public CopiesDecremented(Long orderId, Long bookId, String bookTitle,
                             Integer remainingCopies, UUID correlationId) {
        super(correlationId);
        this.orderId = orderId;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.remainingCopies = remainingCopies;
    }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }
    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }
    public Integer getRemainingCopies() { return remainingCopies; }
    public void setRemainingCopies(Integer remainingCopies) { this.remainingCopies = remainingCopies; }
}
