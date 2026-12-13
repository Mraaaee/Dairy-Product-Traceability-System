package org.example.demo.security;

import org.example.demo.persistence.entity.UserEntity;
import org.springframework.security.core.Authentication;

public final class SecurityUtil {
    private SecurityUtil() {}

    public static UserEntity requireUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthUser)) {
            throw new IllegalArgumentException("未登录");
        }
        return ((AuthUser) authentication.getPrincipal()).getUser();
    }
}
