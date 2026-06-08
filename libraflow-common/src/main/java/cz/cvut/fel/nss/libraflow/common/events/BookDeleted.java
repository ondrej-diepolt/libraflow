package cz.cvut.fel.nss.libraflow.common.events;

/**
 * CatalogService -> OrderService. Notification that a book was deleted (admin op).
 * OrderService may react - e.g. close active loans - or do nothing
 * (depending on the business rules).
 */
public class BookDeleted extends DomainEvent {
    private Long bookId;
    private String reason;

    public BookDeleted() { super(); }

    public BookDeleted(Long bookId, String reason) {
        super();
        this.bookId = bookId;
        this.reason = reason;
    }

    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
