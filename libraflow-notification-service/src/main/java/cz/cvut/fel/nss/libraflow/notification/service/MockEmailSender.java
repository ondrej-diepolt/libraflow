package cz.cvut.fel.nss.libraflow.notification.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Mock implementation of {@link EmailSender} for development and testing.
 * <p>Logs the email content to the console instead of sending a real message.
 * In production, replace this bean with an SMTP, SendGrid, or SES implementation.</p>
 */
@Component
public class MockEmailSender implements EmailSender {

    private static final Logger log = LoggerFactory.getLogger("EMAIL");

    /**
     * {@inheritDoc}
     * <p>This mock prints the email details to the application log.</p>
     */
    @Override
    public void send(String to, String subject, String body) {
        log.info("================================================================");
        log.info("[MOCK EMAIL] To: {}", to);
        log.info("[MOCK EMAIL] Subject: {}", subject);
        log.info("[MOCK EMAIL] Body:\n{}", body);
        log.info("================================================================");
    }
}
