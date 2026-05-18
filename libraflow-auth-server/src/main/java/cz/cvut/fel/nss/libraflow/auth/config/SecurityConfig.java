package cz.cvut.fel.nss.libraflow.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Bezpečnostní konfigurace AuthServeru.
 *
 * <p>AuthServer je <b>identity provider</b>, ne resource server – nevaliduje
 * příchozí JWT (vystavuje je). Většina endpointů je veřejná:</p>
 * <ul>
 *   <li>/api/v1/auth/login – přijímá credentials, vrací JWT</li>
 *   <li>/oauth2/jwks – publikuje veřejný klíč pro resource servery</li>
 *   <li>/actuator/health – health check</li>
 * </ul>
 *
 * <p>BCryptPasswordEncoder bean potřebujeme pro ověření hesla
 * proti hashům uloženým v UserService DB.</p>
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