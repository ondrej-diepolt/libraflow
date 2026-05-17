package cz.cvut.fel.nss.libraflow.user.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Bezpečnostní konfigurace UserService.
 *
 * <p>UserService akceptuje requesty bez autentizace – ta probíhá na API Gateway.
 * Endpoint /api/v1/users/register je veřejný (registrace nového uživatele).
 * Vnitřní endpointy budou později chráněné JWT tokenem (až přidáme API Gateway).</p>
 *
 * <p>Spring Security je zde primárně kvůli BCryptPasswordEncoder
 * pro hashování hesel.</p>
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .headers(headers -> headers.frameOptions(frame -> frame.disable())); // pro H2 console
        return http.build();
    }

    /**
     * BCrypt hash algorithm pro hesla.
     * <p>Stejná instance se používá při registraci (hashing) i při loginu (matches).</p>
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}