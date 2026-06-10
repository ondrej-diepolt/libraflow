package cz.cvut.fel.nss.libraflow.common.security;

import cz.cvut.fel.nss.libraflow.common.exception.UnauthorizedException;
import cz.cvut.fel.nss.libraflow.common.model.Role;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Utility for extracting information from a JWT token.
 * Custom claims: userId, roles, username.
 */
public final class JwtClaimsUtils {

    public static final String CLAIM_USER_ID = "userId";
    public static final String CLAIM_ROLES = "roles";
    public static final String CLAIM_USERNAME = "username";

    public static final String HEADER_USER_ID = "X-User-Id";
    public static final String HEADER_USER_ROLES = "X-User-Roles";
    public static final String HEADER_USERNAME = "X-Username";

    private JwtClaimsUtils() {}

    public static Long currentUserId() {
        Jwt jwt = currentJwt();
        Object userId = jwt.getClaim(CLAIM_USER_ID);
        if (userId == null) throw new UnauthorizedException("Missing userId claim in JWT");
        if (userId instanceof Number n) return n.longValue();
        return Long.parseLong(userId.toString());
    }

    public static Set<Role> currentRoles() {
        Jwt jwt = currentJwt();
        Object rolesClaim = jwt.getClaim(CLAIM_ROLES);
        if (rolesClaim == null) return Collections.emptySet();
        if (rolesClaim instanceof Collection<?> coll) {
            return coll.stream().map(Object::toString).map(Role::valueOf).collect(Collectors.toSet());
        }
        return Set.of(Role.valueOf(rolesClaim.toString()));
    }

    public static boolean isAdmin() { return currentRoles().contains(Role.ROLE_ADMIN); }
    public static boolean isMember() { return currentRoles().contains(Role.ROLE_MEMBER); }

    public static Jwt currentJwt() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) throw new UnauthorizedException("No authentication present");
        Object principal = auth.getPrincipal();
        if (!(principal instanceof Jwt jwt)) throw new UnauthorizedException("Principal is not a JWT token");
        return jwt;
    }

    public static Long parseUserIdHeader(String headerValue) {
        if (headerValue == null || headerValue.isBlank())
            throw new UnauthorizedException("Missing " + HEADER_USER_ID + " header");
        try {
            return Long.parseLong(headerValue.trim());
        } catch (NumberFormatException e) {
            throw new UnauthorizedException("Invalid " + HEADER_USER_ID + " header");
        }
    }

    public static List<Role> parseRolesHeader(String headerValue) {
        if (headerValue == null || headerValue.isBlank()) return Collections.emptyList();
        return Arrays.stream(headerValue.split(","))
                .map(String::trim).filter(s -> !s.isEmpty()).map(Role::valueOf).toList();
    }
}