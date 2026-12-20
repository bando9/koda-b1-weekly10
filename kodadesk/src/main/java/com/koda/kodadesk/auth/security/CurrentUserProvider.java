package com.koda.kodadesk.auth.security;

import java.util.Arrays;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import com.koda.kodadesk.auth.enums.RoleCode;
import com.koda.kodadesk.auth.models.User;
import com.koda.kodadesk.auth.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CurrentUserProvider {
    private final UserRepository userRepository;

    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof Jwt jwt)) {
            throw new InsufficientAuthenticationException("Valid JWT authentication is required");
        }

        long userId = parseUserId(jwt.getSubject());
        return userRepository.findByIdAndIsActiveTrue(userId)
                .orElseThrow(
                        () -> new InsufficientAuthenticationException("Authenticated account is no longer exists"));
    }

    public User requireAnyRole(RoleCode... allowedRoles) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User activeUser = getCurrentUser();

        boolean hasAuthorizedRole = Arrays.stream(allowedRoles).anyMatch(role -> {
            String authority = "ROLE_" + role.name();
            boolean inToken = auth.getAuthorities().stream()
                    .anyMatch(granted -> authority.equals(granted.getAuthority()));
            boolean inDatabase = activeUser.hasRole(role);
            return inToken && inDatabase;
        });

        if (!hasAuthorizedRole) {
            throw new AccessDeniedException("User does not have the required role for this operation");
        }

        return activeUser;
    }

    public User requireRole(RoleCode requiredRole) {
        return requireAnyRole(requiredRole);
    }

    // *Helper
    private Long parseUserId(String subject) {
        try {
            Long id = Long.parseLong(subject);
            if (id <= 0) {
                throw new InsufficientAuthenticationException("Invalid JWT subject");
            }
            return id;
        } catch (NumberFormatException ex) {
            throw new InsufficientAuthenticationException("Invalid JWT subject format");
        }
    }

}
