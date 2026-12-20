package com.koda.kodadesk.auth.dtos;

import java.util.List;

import com.koda.kodadesk.auth.models.User;

public record UserResponse(
        Long id,
        String username,
        String employeeNumber,
        String fullName,
        String email,
        String phone,
        boolean isActive,
        List<String> roles) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmployeeNumber(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getIsActive(),
                user.roleCodes());
    }

}
