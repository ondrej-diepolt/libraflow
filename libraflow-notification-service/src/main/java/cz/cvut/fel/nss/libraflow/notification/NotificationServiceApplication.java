package cz.cvut.fel.nss.libraflow.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

/**
 * NotificationService - pure Kafka consumer.
 * <p>Bez REST API, bez databáze. Reaguje pouze na eventy a "odesílá" e-maily
 * (mock implementace - jen log do konzole).</p>
 */
@SpringBootApplication
@EnableKafka
public class NotificationServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
