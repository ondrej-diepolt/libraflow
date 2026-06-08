package cz.cvut.fel.nss.libraflow.common.events;

import java.util.UUID;

/**
 * OrderService -> NotificationService.
 * Borrow rejected - book unavailable (flow A) or an internal error (flow B).
 */
public class OrderRejected extends DomainEvent {
    private Long orderId;
    private Long userId;
    private String reason;

    public OrderRejected() { super(); }

    public OrderRejected(Long orderId, Long userId, String reason, UUID correlationId) {
        super(correlationId);
        this.orderId = orderId;
        this.userId = userId;
        this.reason = reason;
    }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
