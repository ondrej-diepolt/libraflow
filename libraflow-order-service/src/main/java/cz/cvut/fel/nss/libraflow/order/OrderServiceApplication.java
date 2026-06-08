package cz.cvut.fel.nss.libraflow.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * The main entry point for the Order Microservice of the LibraFlow application.
 * <p>This bootstrapping class initializes the Spring ApplicationContext, enables Kafka
 * message listening, activates background task scheduling (e.g., for overdue order checks),
 * and configures explicit component and repository scanning paths to integrate shared
 * common library modules.</p>
 */
@SpringBootApplication
@EnableKafka
@EnableScheduling
@EnableJpaRepositories(basePackages = "cz.cvut.fel.nss.libraflow.order.repository")
@ComponentScan(basePackages = {
        "cz.cvut.fel.nss.libraflow.order",
        "cz.cvut.fel.nss.libraflow.common"
})
public class OrderServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
