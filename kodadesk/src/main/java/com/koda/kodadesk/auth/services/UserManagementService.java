package com.koda.kodadesk.auth.services;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodadesk.auth.dtos.UserResponse;
import com.koda.kodadesk.auth.enums.RoleCode;
import com.koda.kodadesk.auth.models.Role;
import com.koda.kodadesk.auth.models.User;
import com.koda.kodadesk.auth.repositories.RoleRepository;
import com.koda.kodadesk.auth.repositories.UserRepository;
import com.koda.kodadesk.common.aspect.TrackExecutionTime;
import com.koda.kodadesk.ticket.exceptions.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UserManagementService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    @TrackExecutionTime
    @Transactional(readOnly = true)
    public List<UserResponse> findAll(boolean activeOnly) {
        List<User> users = activeOnly
                ? userRepository.findAll().stream().filter(u -> Boolean.TRUE.equals(u.getIsActive())).toList()
                : userRepository.findAll();

        return users.stream().map(UserResponse::from).toList();
    }

    @TrackExecutionTime
    @Transactional(readOnly = true)
    public UserResponse findById(long id) {
        User user = getEntity(id);
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse assignRole(long userId, RoleCode roleCode) {
        User user = getEntity(userId);
        Role role = roleRepository.findByCode(roleCode)
                .orElseThrow(() -> new ResourceNotFoundException("role '" + roleCode + "' not found"));
        user.assignRole(role);
        return UserResponse.from(user);
    }

    @Transactional
    @TrackExecutionTime
    public UserResponse revokeRole(long userId, RoleCode code) {
        User user = getEntity(userId);
        Role role = roleRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("role '" + code + "' not found"));

        if (user.roleCodes().size() <= 1 && user.hasRole(code)) {
            throw new IllegalStateException("cannot revoke the user's");
        }

        user.revokeRole(role);
        return UserResponse.from(user);
    }

    @Transactional
    @TrackExecutionTime
    public UserResponse activate(long userId) {
        User user = getEntity(userId);
        user.activate();
        return UserResponse.from(user);
    }

    @Transactional
    @TrackExecutionTime
    public UserResponse deactivate(long userId) {
        User user = getEntity(userId);
        user.deactivate();
        return UserResponse.from(user);
    }

    // *Helper
    private User getEntity(long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
    }

}
