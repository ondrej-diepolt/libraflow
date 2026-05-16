package cz.cvut.fel.nss.libraflow.common.events;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;
import java.util.UUID;

/**
 * Abstraktní základ pro všechny Kafka eventy v systému.
 *
 * <p>Společné metadata:</p>
 * <ul>
 *   <li>eventId – unikátní ID pro idempotency check v consumer</li>
 *   <li>occurredAt – timestamp vzniku eventu</li>
 *   <li>correlationId – sleduje Saga flow napříč službami
 *       (např. orderId u celého borrow flow)</li>
 * </ul>
 *
 * <p>Konkrétní eventy (BookBorrowRequested, CopiesDecremented, atd.) rozšiřují
 * tuto třídu a přidávají doménová pole.</p>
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