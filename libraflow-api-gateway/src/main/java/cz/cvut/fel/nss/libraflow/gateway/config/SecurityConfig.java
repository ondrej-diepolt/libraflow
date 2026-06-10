package cz.cvut.fel.nss.libraflow.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Security configuration for the API Gateway.
 *
 * <p>The Gateway acts as an OAuth2 Resource Server - it validates incoming JWT
 * tokens using the public key fetched from the Auth Server's JWKS endpoint.</p>
 *
 * <p>Public endpoints (no JWT required):</p>
 * <ul>
 *   <li>/api/v1/auth/** - login endpoint (otherwise login would be impossible)</li>
 *   <li>POST /api/v1/users/register - self-service registration</li>
 *   <li>GET /api/v1/books/** - browse the catalog (read-only, public)</li>
 *   <li>GET /api/v1/authors/** - browse authors (read-only, public)</li>
 *   <li>/actuator/health - health check</li>
 * </ul>
 *
 * <p>Everything else requires a valid JWT.</p>
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/**").permitAll()
                        .requestMatchers("/api/v1/auth/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/users/register").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/books/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/authors/**").permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthConverter())));
        return http.build();
    }

    /**
     * Converts the JWT "roles" claim (List<String>) into Spring Security GrantedAuthorities.
     * <p>Without this Spring would expect scope-based claims (scp/scope), but we use a
     * custom 'roles' claim issued by the Auth Server.</p>
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthConverter() {
        JwtAuthenticationConverter conv = new JwtAuthenticationConverter();
        conv.setJwtGrantedAuthoritiesConverter(new RolesClaimConverter());
        return conv;
    }

    /**
     * Maps the JWT 'roles' claim to Spring Security authorities.
     */
    static class RolesClaimConverter implements Converter<Jwt, Collection<GrantedAuthority>> {
        @Override
        public Collection<GrantedAuthority> convert(Jwt jwt) {
            Object roles = jwt.getClaim("roles");
            if (roles instanceof Collection<?> c) {
                return c.stream()
                        .map(Object::toString)
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList());
            }
            return List.of();
        }
    }
}