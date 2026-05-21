package cz.cvut.fel.nss.libraflow.user.service;

import cz.cvut.fel.nss.libraflow.common.dto.UserDto;
import cz.cvut.fel.nss.libraflow.common.dto.UserRegistrationDto;
import cz.cvut.fel.nss.libraflow.common.events.UserRegistered;
import cz.cvut.fel.nss.libraflow.common.exception.ConflictException;
import cz.cvut.fel.nss.libraflow.common.exception.NotFoundException;
import cz.cvut.fel.nss.libraflow.common.model.Role;
import cz.cvut.fel.nss.libraflow.user.kafka.UserEventPublisher;
import cz.cvut.fel.nss.libraflow.user.model.User;
import cz.cvut.fel.nss.libraflow.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logika pro správu uživatelů.
 *
 * <p>Use cases:</p>
 * <ul>
 *   <li>UC-05 register: vytvoření nového MEMBER uživatele</li>
 *   <li>Lookup metody pro Auth Server (validace credentials při loginu)</li>
 * </ul>
 *
 * <p>Spring @Transactional zajistí, že každá veřejná metoda běží v rámci
 * jedné DB transakce – při chybě se vše roluje zpátky.</p>
 */
@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserEventPublisher eventPublisher;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       UserEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.eventPublisher = eventPublisher;
    }

    /**
     * UC-05: Registrace nového uživatele.
     *
     * <ol>
     *   <li>Validuje unikátnost username a email</li>
     *   <li>Hashuje heslo BCryptem</li>
     *   <li>Ukládá s default rolí ROLE_MEMBER</li>
     * </ol>
     *
     * @throws ConflictException pokud username nebo email už existuje
     */
    @Transactional
    public UserDto register(UserRegistrationDto dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new ConflictException("Username '" + dto.getUsername() + "' is already taken");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new ConflictException("Email '" + dto.getEmail() + "' is already registered");
        }

        User user = new User(
                dto.getUsername(),
                dto.getEmail(),
                passwordEncoder.encode(dto.getPassword()),
                dto.getFirstName(),
                dto.getLastName(),
                Role.ROLE_MEMBER
        );
        user = userRepository.save(user);

        log.info("Registered new user id={} username={}", user.getId(), user.getUsername());

        eventPublisher.publishUserRegistered(new UserRegistered(
                user.getId(), user.getUsername(), user.getEmail(),
                user.getFirstName(), user.getLastName()
        ));

        return toDto(user);
    }

    /**
     * Najde uživatele podle ID.
     */
    @Transactional(readOnly = true)
    public UserDto findById(Long id) {
        return userRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> NotFoundException.of("User", id));
    }

    /**
     * Najde uživatele podle username. Použito Auth Serverem při loginu.
     */
    @Transactional(readOnly = true)
    public UserDto findByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(this::toDto)
                .orElseThrow(() -> NotFoundException.of("User", username));
    }

    /**
     * Vrátí entitu User (s password hashem) – pro Auth Server lookup.
     * <p>Interní použití, nevracet ven přes REST!</p>
     */
    @Transactional(readOnly = true)
    public User findUserEntityByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> NotFoundException.of("User", username));
    }

    /**
     * Konvertuje JPA entitu na DTO (bez password hashe).
     */
    private UserDto toDto(User user) {
        return new UserDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole()
        );
    }
}