package com.koda.kodadesk.common.security;

import org.springframework.stereotype.Component;

import com.koda.kodadesk.auth.enums.RoleCode;
import com.koda.kodadesk.auth.models.User;
import com.koda.kodadesk.auth.repositories.UserRepository;
import com.koda.kodadesk.ticket.exceptions.InvalidTicketRequestException;
import com.koda.kodadesk.ticket.exceptions.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CurrentUserProvider {
    private final UserRepository repository;

    public User getCurrentUser(Long userId) {
        if (userId == null || userId <= 0) {
            throw new InvalidTicketRequestException("Header user is required");
        }
        return repository.findWithRolesById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("user not found with ID: " + userId));
    }

    public void requireRole(User user, RoleCode requiredRole) {
        if (!user.hasRole(requiredRole)) {
            throw new SecurityException("Access denied. Required Role: " + requiredRole);
        }
    }

    public void requireAnyRole(User user, RoleCode... allowedRoles) {
        for (RoleCode role : allowedRoles) {
            if (user.hasRole(role)) {
                return;
            }
        }
        throw new SecurityException("Access denied. Insufficient role privilages");
    }

}
