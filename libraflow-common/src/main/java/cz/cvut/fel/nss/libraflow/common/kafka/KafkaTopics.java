package cz.cvut.fel.nss.libraflow.common.kafka;

/**
 * Centrální definice Kafka topiců používaných v LibraFlow Saga choreography.
 *
 * <p>Mapování producent → konzument(i):</p>
 * <ul>
 *   <li>ORDERS – OrderService → CatalogService (BookBorrowRequested, BookReturned)</li>
 *   <li>CATALOG – CatalogService → OrderService (CopiesDecremented, CopiesIncremented,
 *       BookUnavailable, BookDeleted)</li>
 *   <li>NOTIFICATIONS – OrderService → NotificationService (OrderApproved, OrderRejected,
 *       DueDateApproaching)</li>
 *   <li>USERS – UserService → NotificationService (UserRegistered)</li>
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