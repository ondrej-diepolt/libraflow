package cz.cvut.fel.nss.libraflow.order.scheduler;

import cz.cvut.fel.nss.libraflow.common.events.DueDateApproaching;
import cz.cvut.fel.nss.libraflow.order.kafka.OrderEventPublisher;
import cz.cvut.fel.nss.libraflow.order.model.Order;
import cz.cvut.fel.nss.libraflow.order.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Scheduled job that publishes {@link DueDateApproaching} events for orders
 * whose due date falls within the configured reminder window.
 * <p>Depends on {@link OrderEventPublisher} (interface) so the messaging
 * backend can be swapped without changes here.</p>
 */
@Component
public class DueDateReminderScheduler {
    private static final Logger log = LoggerFactory.getLogger(DueDateReminderScheduler.class);

    private final OrderRepository orderRepository;
    private final OrderEventPublisher publisher;

    /** Number of days before the due date at which the reminder is sent. */
    @Value("${libraflow.scheduler.reminder-days-before:3}")
    private int reminderDaysBefore;

    public DueDateReminderScheduler(OrderRepository orderRepository, OrderEventPublisher publisher) {
        this.orderRepository = orderRepository;
        this.publisher = publisher;
    }

    /**
     * Runs on the configured cron schedule and publishes a reminder event
     * for each order whose due date equals {@code today + reminderDaysBefore}.
     */
    @Scheduled(cron = "${libraflow.scheduler.reminder-cron:0 0 8 * * *}")
    @Transactional
    public void sendDueDateReminders() {
        LocalDate targetDate = LocalDate.now().plusDays(reminderDaysBefore);
        List<Order> dueOrders = orderRepository.findUpcomingDueDates(targetDate);

        log.info("Scheduler: found {} order(s) with dueDate={}", dueOrders.size(), targetDate);

        for (Order order : dueOrders) {
            try {
                publisher.publishDueDateApproaching(new DueDateApproaching(order.getId(), order.getUserId(), order.getBookId(), order.getDueDate()));
                log.info("Published DueDateApproaching for orderId={}", order.getId());
            } catch (Exception e) {
                log.error("Failed to publish reminder for orderId={}", order.getId(), e);
            }
        }
    }
}
