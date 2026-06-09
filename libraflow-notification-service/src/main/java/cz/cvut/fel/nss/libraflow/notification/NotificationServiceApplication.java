package cz.cvut.fel.nss.libraflow.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

/**
 * Entry point for the Notification microservice.
 * <p>Pure Kafka consumer — no REST API, no database. Reacts to domain events
 * and delegates email delivery to the configured {@link cz.cvut.fel.nss.libraflow.notification.service.EmailSender}
 * implementation (mock: logs to console).</p>
 */
@SpringBootApplication
@EnableKafka
public class NotificationServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
