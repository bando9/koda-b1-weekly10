package com.koda.kodadesk.supportteam.controllers;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.koda.kodadesk.supportteam.dtos.SupportTeamRequest;
import com.koda.kodadesk.supportteam.dtos.SupportTeamResponse;
import com.koda.kodadesk.supportteam.dtos.UpdateSupportTeamRequest;
import com.koda.kodadesk.supportteam.services.SupportTeamService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/support-teams")
@Validated
@RequiredArgsConstructor
@Tag(name = "Support Team", description = "Support Team management API")
@SecurityRequirement(name = "bearerAuth")
public class SupportTeamController {
    private final SupportTeamService supportTeamService;

    @GetMapping
    @Operation(summary = "Get all support teams")
    public ResponseEntity<List<SupportTeamResponse>> findAll(
            @RequestParam(defaultValue = "false") boolean activeOnly) {
        return ResponseEntity.ok(supportTeamService.findAll(activeOnly));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get support team by ID")
    public ResponseEntity<SupportTeamResponse> findById(
            @PathVariable @Positive long id) {
        return ResponseEntity.ok(supportTeamService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new support team (ADMIN only)")
    public ResponseEntity<SupportTeamResponse> create(
            @Valid @RequestBody SupportTeamRequest request) {

        SupportTeamResponse created = supportTeamService.create(request);
        URI location = UriComponentsBuilder
                .fromPath("/api/support-teams/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update support team details (ADMIN only)")
    public ResponseEntity<SupportTeamResponse> update(
            @PathVariable @Positive long id,
            @Valid @RequestBody UpdateSupportTeamRequest request) {
        return ResponseEntity.ok(supportTeamService.update(id, request));
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activate support team (ADMIN only)")
    public ResponseEntity<SupportTeamResponse> activate(
            @PathVariable @Positive long id) {
        return ResponseEntity.ok(supportTeamService.activate(id));
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Deactivate support team (ADMIN only)")
    public ResponseEntity<SupportTeamResponse> deactivate(
            @PathVariable @Positive long id) {
        return ResponseEntity.ok(supportTeamService.deactivate(id));
    }

}
