package cz.cvut.fel.nss.libraflow.user.config;

import cz.cvut.fel.nss.libraflow.common.model.Role;
import cz.cvut.fel.nss.libraflow.user.model.User;
import cz.cvut.fel.nss.libraflow.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seed data inicializátor pre UserService.
 *
 * <p>Spustí sa automaticky pri štarte aplikácie a vytvorí základných
 * používateľov, ak ešte v DB neexistujú (idempotentné – bezpečné
 * pre každý reštart aj prvé spustenie).</p>
 *
 * <p>Vytvorení používatelia:</p>
 * <ul>
 *   <li><b>admin</b> / admin123 – rola ROLE_ADMIN</li>
 *   <li><b>member</b> / member123 – rola ROLE_MEMBER</li>
 * </ul>
 *
 * <p>Heslá sú hashované cez BCrypt – rovnaký PasswordEncoder aký
 * používa AuthServer pri overení credentials.</p>
 */
@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        log.info("DataInitializer: checking seed users...");
        createIfMissing("admin",  "admin@libraflow.cz",  "admin123",  "System", "Administrator", Role.ROLE_ADMIN);
        createIfMissing("member", "member@libraflow.cz", "member123", "Test",   "Member",         Role.ROLE_MEMBER);
        log.info("DataInitializer: seed users OK (total users: {})", userRepository.count());
    }

    private void createIfMissing(String username, String email, String rawPassword,
                                 String firstName, String lastName, Role role) {
        if (userRepository.existsByUsername(username)) {
            log.debug("User '{}' already exists – skipping", username);
            return;
        }
        User user = new User(
                username,
                email,
                passwordEncoder.encode(rawPassword),
                firstName,
                lastName,
                role
        );
        userRepository.save(user);
        log.info("Created seed user: username={} role={}", username, role);
    }
}