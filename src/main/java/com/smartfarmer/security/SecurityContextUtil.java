package com.smartfarmer.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityContextUtil {
    private SecurityContextUtil() {}

    public static String currentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth == null ? null : auth.getName();
    }

    public static void requireRole(String role) {
        if (!hasRole(role)) {
            throw new IllegalArgumentException("forbidden");
        }
    }

    public static boolean hasRole(String role) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        String expected = "ROLE_" + role;
        for (GrantedAuthority a : auth.getAuthorities()) {
            if (expected.equals(a.getAuthority())) return true;
        }
        return false;
    }
}

