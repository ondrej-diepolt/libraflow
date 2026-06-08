package cz.cvut.fel.nss.libraflow.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * Main entry point of the user service - a standalone Spring Boot application.
 *
 * <p>Responsibilities:</p>
 * <ul>
 *   <li>Self-service registration of new users (UC-05)</li>
 *   <li>User lookups for the Auth Server (credential validation at login)</li>
 *   <li>Publishing the UserRegistered event to the Kafka topic 'users'
 *       (NotificationService -> welcome e-mail)</li>
 * </ul>
 *
 * <p>The component scan also includes the libraflow-common package to activate
 * the shared GlobalExceptionHandler and other shared components.</p>
 */
@SpringBootApplication
@ComponentScan(basePackages = {
        "cz.cvut.fel.nss.libraflow.user",
        "cz.cvut.fel.nss.libraflow.common"
})
public class UserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}