package cz.cvut.fel.nss.libraflow.notification.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Mock e-mail sender. V production by zde byla integrace na SMTP/SendGrid/SES.
 * <p>Pro semestrální projekt: jen log do konzole (NotificationService je čistě
 * demonstrace event-driven konzumace).</p>
 */
@Component
public class MockEmailSender {

    private static final Logger log = LoggerFactory.getLogger("EMAIL");

    public void send(String to, String subject, String body) {
        log.info("================================================================");
        log.info("[MOCK EMAIL] To: {}", to);
        log.info("[MOCK EMAIL] Subject: {}", subject);
        log.info("[MOCK EMAIL] Body:\n{}", body);
        log.info("================================================================");
    }
}
