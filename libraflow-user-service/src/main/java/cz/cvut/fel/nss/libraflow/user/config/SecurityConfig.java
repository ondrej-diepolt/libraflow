package cz.cvut.fel.nss.libraflow.user.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security configuration for the user service.
 *
 * <p>The user service accepts requests without authentication - that happens at
 * the API Gateway. The /api/v1/users/register endpoint is public (new-user
 * registration). Internal endpoints will later be protected by a JWT (once the
 * API Gateway is in place).</p>
 *
 * <p>Spring Security is present here mainly for the BCryptPasswordEncoder used
 * to hash passwords.</p>
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .headers(headers -> headers.frameOptions(frame -> frame.disable())); // for the H2 console
        return http.build();
    }

    /**
     * BCrypt password hashing algorithm.
     * <p>The same instance is used both at registration (hashing) and at login (matches).</p>
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}