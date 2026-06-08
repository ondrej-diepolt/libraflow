package cz.cvut.fel.nss.libraflow.notification.service;

/**
 * Contract for sending email notifications.
 * <p>Business code depends on this interface. To switch from the mock
 * implementation to a real SMTP/SendGrid/SES provider, supply a new
 * {@code @Component} that implements this interface — no other code changes
 * are required.</p>
 */
public interface EmailSender {

    /**
     * Sends an email message.
     *
     * @param to      recipient email address
     * @param subject email subject line
     * @param body    plain-text email body
     */
    void send(String to, String subject, String body);
}
