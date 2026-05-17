package cz.cvut.fel.nss.libraflow.common.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class OrderCreateDto {
    @NotNull(message = "bookId je povinné")
    private Long bookId;

    @Min(value = 1, message = "Minimální doba výpůjčky je 1 den")
    @Max(value = 30, message = "Maximální doba výpůjčky je 30 dní")
    private int borrowDays;

    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }

    public int getBorrowDays() { return borrowDays; }
    public void setBorrowDays(int borrowDays) { this.borrowDays = borrowDays; }
}
