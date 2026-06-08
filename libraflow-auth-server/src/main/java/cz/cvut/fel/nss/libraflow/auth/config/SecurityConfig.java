package cz.cvut.fel.nss.libraflow.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security configuration for the Auth Server.
 *
 * <p>The Auth Server is an <b>identity provider</b>, not a resource server - it
 * does not validate incoming JWTs (it issues them). Most endpoints are public:</p>
 * <ul>
 *   <li>/api/v1/auth/login - accepts credentials, returns a JWT</li>
 *   <li>/oauth2/jwks - publishes the public key for resource servers</li>
 *   <li>/actuator/health - health check</li>
 * </ul>
 *
 * <p>The BCryptPasswordEncoder bean is needed to verify passwords against the
 * hashes stored in the user service DB.</p>
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/v1/auth/login").permitAll()
                        .requestMatchers("/oauth2/jwks").permitAll()
                        .requestMatchers("/actuator/**").permitAll()
                        .anyRequest().authenticated()
                );
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}