package com.koda.kodadesk.auth.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.koda.kodadesk.auth.dtos.AssignRoleRequest;
import com.koda.kodadesk.auth.dtos.UserResponse;
import com.koda.kodadesk.auth.enums.RoleCode;
import com.koda.kodadesk.auth.services.UserManagementService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@Validated
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "User Management", description = "User Management API")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class UserController {
    private final UserManagementService userManagementService;

    @GetMapping
    @Operation(summary = "Get all users (ADMIN only)")
    public ResponseEntity<List<UserResponse>> findAll(
            @RequestParam(defaultValue = "false") boolean activeOnly) {
        return ResponseEntity.ok(userManagementService.findAll(activeOnly));
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get user by userID (ADMIN only)")
    public ResponseEntity<UserResponse> findById(@PathVariable @Positive long userId) {
        return ResponseEntity.ok(userManagementService.findById(userId));
    }

    @PostMapping("/{id}/roles")
    @Operation(summary = "Assign a role by user ID (ADMIN only)")
    public ResponseEntity<UserResponse> assignRole(
            @PathVariable @Positive long id,
            @Valid @RequestBody AssignRoleRequest request) {
        return ResponseEntity.ok(userManagementService.assignRole(id, request.roleCode()));
    }

    @PostMapping("/{id}/roles/{roleCode}")
    @Operation(summary = "Revoke a role by user ID (ADMIN only)")
    public ResponseEntity<UserResponse> revokeRole(
            @PathVariable @Positive long id,
            @PathVariable RoleCode roleCode) {
        return ResponseEntity.ok(userManagementService.revokeRole(id, roleCode));
    }

    @PostMapping("/{id}/activate")
    @Operation(summary = "Activate user account by user ID (ADMIN only)")
    public ResponseEntity<UserResponse> activate(
            @PathVariable @Positive long id) {
        return ResponseEntity.ok(userManagementService.activate(id));
    }

    @PostMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate user account by user ID (ADMIN only)")
    public ResponseEntity<UserResponse> deactivate(
            @PathVariable @Positive long id) {
        return ResponseEntity.ok(userManagementService.deactivate(id));
    }

}
