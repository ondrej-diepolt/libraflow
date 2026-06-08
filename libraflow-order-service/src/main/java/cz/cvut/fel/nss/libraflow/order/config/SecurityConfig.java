package cz.cvut.fel.nss.libraflow.order.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.core.convert.converter.Converter;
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
 * JWT Resource Server security configuration.
 * <p>Validates incoming JSON Web Tokens (JWT) issued by the LibraFlow Auth Server.
 * Enforces stateless session management, establishes endpoint access rules, and
 * wires up custom claim converters to translate JWT tokens into Spring Security authentication.</p>
 */
@Configuration
public class SecurityConfig {

    /**
     * Configures the HTTP security filter chain.
     * <p>Disables CSRF protection (since the API is stateless), enforces a stateless session policy,
     * permits anonymous access to actuator endpoints, and requires authentication for all other requests,
     * including user-specific order paths.</p>
     *
     * @param http the {@link HttpSecurity} builder used to define authorization rules
     * @return the fully built {@link SecurityFilterChain}
     * @throws Exception if an error occurs during HTTP security configuration
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/**").permitAll()
                        .requestMatchers("/api/v1/orders/my").authenticated()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthConverter())));
        return http.build();
    }

    /**
     * Configures the authentication converter for extracting claims from JWTs.
     * <p>Overrides the default authority mapping mechanism by plugging in a custom
     * converter targeting the 'roles' claim.</p>
     *
     * @return a customized {@link JwtAuthenticationConverter}
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthConverter() {
        JwtAuthenticationConverter conv = new JwtAuthenticationConverter();
        conv.setJwtGrantedAuthoritiesConverter(new RolesClaimConverter());
        return conv;
    }

    /**
     * Converter implementation that maps the 'roles' JWT claim list into Spring Security
     * {@link GrantedAuthority} objects.
     */
    static class RolesClaimConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

        /**
         * Converts the given {@link Jwt} into a collection of granted authorities.
         * <p>Extracts the 'roles' claim array, casts elements to strings, and maps them to
         * {@link SimpleGrantedAuthority} objects. Returns an empty list if the claim is missing or invalid.</p>
         *
         * @param jwt the source JSON Web Token containing claims
         * @return a collection of granted authorities derived from the 'roles' claim
         */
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
