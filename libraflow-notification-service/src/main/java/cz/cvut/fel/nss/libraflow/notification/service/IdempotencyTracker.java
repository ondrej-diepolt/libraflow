package cz.cvut.fel.nss.libraflow.notification.service;

import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * In-memory LRU cache pro idempotency check.
 * <p>Pro production: použít Redis nebo persistent table (inbox pattern).
 * Pro semester: stačí toto - ochrana proti duplicitnímu eventu.</p>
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
     * @return true pokud event ještě nebyl zpracován, false pokud už ano
     */
    public boolean markIfFirst(UUID eventId) {
        synchronized (seen) {
            if (seen.containsKey(eventId)) return false;
            seen.put(eventId, Boolean.TRUE);
            return true;
        }
    }
}
