package cz.cvut.fel.nss.libraflow.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Hlavní vstupní bod UserService – samostatná Spring Boot aplikace.
 *
 * <p>Zodpovědnosti:</p>
 * <ul>
 *   <li>Self-service registrace nových uživatelů (UC-05)</li>
 *   <li>Lookup uživatelů pro Auth Server (validace credentials při loginu)</li>
 *   <li>Publishing UserRegistered eventu do Kafka topicu 'users'
 *       (NotificationService → uvítací e-mail)</li>
 * </ul>
 */
@SpringBootApplication
public class UserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}