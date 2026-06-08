package cz.cvut.fel.nss.libraflow.notification.service;

import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * In-memory LRU cache used for idempotency checks on incoming Kafka events.
 * <p>For production use, replace with a Redis-backed or persistent-table
 * implementation (transactional outbox / inbox pattern).
 * For the semester project this is sufficient — it protects against
 * duplicate event delivery within the same JVM lifetime.</p>
 */
@Component
public class IdempotencyTracker {

    private static final int MAX_SIZE = 10_000;

    private final Map<UUID, Boolean> seen = Collections.synchronizedMap(
            new LinkedHashMap<>(MAX_SIZE, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<UUID, Boolean> eldest) {
                    return size() > MAX_SIZE;
                }
            }
    );

    /**
     * Marks an event ID as processed on first call; subsequent calls return {@code false}.
     *
     * @param eventId the unique ID of the domain event
     * @return {@code true} if this is the first time the event has been seen,
     *         {@code false} if it is a duplicate
     */
    public boolean markIfFirst(UUID eventId) {
        synchronized (seen) {
            if (seen.containsKey(eventId)) return false;
            seen.put(eventId, Boolean.TRUE);
            return true;
        }
    }
}
