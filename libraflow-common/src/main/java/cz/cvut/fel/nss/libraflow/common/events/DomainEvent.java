package cz.cvut.fel.nss.libraflow.common.events;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;
import java.util.UUID;

/**
 * Base class for all domain events in the system.
 *
 * <p>Common metadata:</p>
 * <ul>
 *   <li>eventId - unique id used for idempotency checks on the consumer side</li>
 *   <li>occurredAt - timestamp when the event was created</li>
 *   <li>correlationId - tracks a Saga flow across services (e.g. orderId for a borrow flow)</li>
 * </ul>
 *
 * <p>Concrete events (BookBorrowRequested, CopiesDecremented, ...) extend this
 * class and add their domain fields.</p>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public abstract class DomainEvent {

    private UUID eventId;
    private Instant occurredAt;
    private UUID correlationId;

    protected DomainEvent() {
        this.eventId = UUID.randomUUID();
        this.occurredAt = Instant.now();
    }

    protected DomainEvent(UUID correlationId) {
        this();
        this.correlationId = correlationId;
    }

    public UUID getEventId() { return eventId; }
    public void setEventId(UUID eventId) { this.eventId = eventId; }

    public Instant getOccurredAt() { return occurredAt; }
    public void setOccurredAt(Instant occurredAt) { this.occurredAt = occurredAt; }

    public UUID getCorrelationId() { return correlationId; }
    public void setCorrelationId(UUID correlationId) { this.correlationId = correlationId; }
}