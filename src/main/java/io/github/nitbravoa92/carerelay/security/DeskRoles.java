package io.github.nitbravoa92.carerelay.security;

import org.springframework.security.core.Authentication;

public final class DeskRoles {

    private DeskRoles() {
    }

    public static boolean isCoordinator(Authentication authentication) {
        return hasAuthority(authentication, "ROLE_COORDINATOR");
    }

    private static boolean hasAuthority(Authentication authentication, String authorityName) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authorityName.equals(authority.getAuthority()));
    }
}
