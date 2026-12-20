package com.koda.kodadesk.auth.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(max = 50) String username,
        @NotBlank @Size(max = 30) String employeeNumber,
        @NotBlank @Size(max = 120) String fullName,
        @NotBlank @Size(max = 150) String email,
        @Size(max = 25) String phone,
        @NotBlank @Size(min = 8, max = 12) String password) {

    @Override
    public String toString() {
        return "RegisterRequest[REDACTED]";
    }
}
