package cz.cvut.fel.nss.libraflow.catalog.kafka;

import cz.cvut.fel.nss.libraflow.common.events.BookDeleted;
import cz.cvut.fel.nss.libraflow.common.events.BookUnavailable;
import cz.cvut.fel.nss.libraflow.common.events.CopiesDecremented;
import cz.cvut.fel.nss.libraflow.common.events.CopiesIncremented;

public interface CatalogEventPublisher {
    void publishCopiesDecremented(CopiesDecremented event);
    void publishCopiesIncremented(CopiesIncremented event);
    void publishBookUnavailable(BookUnavailable event);
    void publishBookDeleted(BookDeleted event);
}
