package cz.cvut.fel.nss.libraflow.common.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * DTO for the borrow request input (UC-01).
 */
public class OrderCreateDto {
    @NotNull(message = "bookId is required")
    private Long bookId;

    @Min(value = 1, message = "Minimum borrow period is 1 day")
    @Max(value = 30, message = "Maximum borrow period is 30 days")
    private int borrowDays;

    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }

    public int getBorrowDays() { return borrowDays; }
    public void setBorrowDays(int borrowDays) { this.borrowDays = borrowDays; }
}