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
 * Bezpečnostní konfigurace API Gateway.
 *
 * <p>Gateway funguje jako OAuth2 Resource Server – validuje příchozí JWT
 * tokeny pomocí veřejného klíče staženého z JWKS endpointu Auth Serveru.</p>
 *
 * <p>Veřejné endpointy (bez JWT):</p>
 * <ul>
 *   <li>/api/v1/auth/** – login endpoint (jinak by nešlo se přihlásit)</li>
 *   <li>POST /api/v1/users/register – self-service registrace</li>
 *   <li>GET /api/v1/books/** – browse katalogu (read-only, public)</li>
 *   <li>GET /api/v1/authors/** – browse autorů (read-only, public)</li>
 *   <li>/actuator/health – health check</li>
 * </ul>
 *
 * <p>Vše ostatní vyžaduje validní JWT.</p>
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
     * Konvertuje JWT claim "roles" (List<String>) na Spring Security GrantedAuthority.
     * <p>Bez tohoto by Spring čekal scope-based claims (scp/scope), ale my používáme
     * custom claim 'roles' z Auth Serveru.</p>
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthConverter() {
        JwtAuthenticationConverter conv = new JwtAuthenticationConverter();
        conv.setJwtGrantedAuthoritiesConverter(new RolesClaimConverter());
        return conv;
    }

    /**
     * Mapování JWT 'roles' claim na Spring Security autority.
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