package cz.cvut.fel.nss.libraflow.common.kafka;

/**
 * Central definition of the Kafka topics used in the LibraFlow Saga choreography.
 *
 * <p>Producer -> consumer(s) mapping:</p>
 * <ul>
 *   <li>ORDERS - OrderService -> CatalogService (BookBorrowRequested, BookReturned)</li>
 *   <li>CATALOG - CatalogService -> OrderService (CopiesDecremented, CopiesIncremented, BookUnavailable, BookDeleted)</li>
 *   <li>NOTIFICATIONS - OrderService -> NotificationService (OrderApproved, OrderRejected, DueDateApproaching)</li>
 *   <li>USERS - UserService -> NotificationService (UserRegistered)</li>
 * </ul>
 */
public final class KafkaTopics {

    public static final String ORDERS = "orders";
    public static final String CATALOG = "catalog";
    public static final String NOTIFICATIONS = "notifications";
    public static final String USERS = "users";

    private KafkaTopics() {
        // utility class - prevent instantiation
    }
}