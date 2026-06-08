package cz.cvut.fel.nss.libraflow.catalog.kafka;

import cz.cvut.fel.nss.libraflow.common.events.BookDeleted;
import cz.cvut.fel.nss.libraflow.common.events.BookUnavailable;
import cz.cvut.fel.nss.libraflow.common.events.CopiesDecremented;
import cz.cvut.fel.nss.libraflow.common.events.CopiesIncremented;

/**
 * Publisher interface for broadcasting catalog-related domain events to Kafka.
 * Abstracts the underlying message broker implementation from the business logic.
 */
public interface CatalogEventPublisher {

    /**
     * Publishes an event indicating that available book copies were decremented (e.g., after a successful checkout).
     *
     * @param event the event payload containing book ID and updated copy count
     */
    void publishCopiesDecremented(CopiesDecremented event);

    /**
     * Publishes an event indicating that available book copies were incremented (e.g., after a return).
     *
     * @param event the event payload containing book ID and updated copy count
     */
    void publishCopiesIncremented(CopiesIncremented event);

    /**
     * Publishes an event indicating that a book has become unavailable (zero copies left).
     *
     * @param event the event payload containing the unavailable book's ID
     */
    void publishBookUnavailable(BookUnavailable event);

    /**
     * Publishes an event indicating that a book was completely removed from the catalog.
     *
     * @param event the event payload containing the deleted book's ID
     */
    void publishBookDeleted(BookDeleted event);
}