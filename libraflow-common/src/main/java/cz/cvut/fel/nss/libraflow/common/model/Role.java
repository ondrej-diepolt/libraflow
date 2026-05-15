package cz.cvut.fel.nss.libraflow.common.model;

/**
 * Uživatelské role v systému LibraFlow.
 * Prefix ROLE_ je vyžadován pro kompatibilitu se Spring Security.
 */
public enum Role {
    ROLE_ADMIN,
    ROLE_MEMBER
}