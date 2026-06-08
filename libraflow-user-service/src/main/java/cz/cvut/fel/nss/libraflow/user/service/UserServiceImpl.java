package cz.cvut.fel.nss.libraflow.user.service;

import cz.cvut.fel.nss.libraflow.common.dto.UserDto;
import cz.cvut.fel.nss.libraflow.common.dto.UserRegistrationDto;
import cz.cvut.fel.nss.libraflow.common.events.UserRegistered;
import cz.cvut.fel.nss.libraflow.common.exception.ConflictException;
import cz.cvut.fel.nss.libraflow.common.exception.NotFoundException;
import cz.cvut.fel.nss.libraflow.user.kafka.UserEventPublisher;
import cz.cvut.fel.nss.libraflow.user.mapper.UserMapper;
import cz.cvut.fel.nss.libraflow.user.model.User;
import cz.cvut.fel.nss.libraflow.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Default {@link UserService} implementation. Each public method runs in a single
 * DB transaction; on error everything is rolled back.
 */
@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserEventPublisher eventPublisher;
    private final UserMapper userMapper;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder,
                           UserEventPublisher eventPublisher, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.eventPublisher = eventPublisher;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional
    public UserDto register(UserRegistrationDto dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new ConflictException("Username '" + dto.getUsername() + "' is already taken");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new ConflictException("Email '" + dto.getEmail() + "' is already registered");
        }

        String passwordHash = passwordEncoder.encode(dto.getPassword());
        User user = userMapper.toEntity(dto, passwordHash);
        user = userRepository.save(user);

        log.info("Registered new user id={} username={}", user.getId(), user.getUsername());

        eventPublisher.publishUserRegistered(new UserRegistered(
                user.getId(), user.getUsername(), user.getEmail(),
                user.getFirstName(), user.getLastName()
        ));

        return userMapper.toDto(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto findById(Long id) {
        return userRepository.findById(id)
                .map(userMapper::toDto)
                .orElseThrow(() -> NotFoundException.of("User", id));
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto findByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(userMapper::toDto)
                .orElseThrow(() -> NotFoundException.of("User", username));
    }

    @Override
    @Transactional(readOnly = true)
    public User findUserEntityByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> NotFoundException.of("User", username));
    }
}