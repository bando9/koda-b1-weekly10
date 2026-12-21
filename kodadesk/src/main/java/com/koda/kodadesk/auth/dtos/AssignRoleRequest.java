package com.koda.kodadesk.auth.dtos;

import com.koda.kodadesk.auth.enums.RoleCode;

import jakarta.validation.constraints.NotNull;

public record AssignRoleRequest(
        @NotNull RoleCode roleCode) {

}
