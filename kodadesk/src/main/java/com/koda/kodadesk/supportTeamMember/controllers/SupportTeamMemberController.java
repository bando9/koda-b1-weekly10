package com.koda.kodadesk.supportteammember.controllers;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.koda.kodadesk.supportteammember.dtos.AddTeamMemberRequest;
import com.koda.kodadesk.supportteammember.dtos.SupportTeamMemberResponse;
import com.koda.kodadesk.supportteammember.dtos.UpdateSupportTeamMemberRequest;
import com.koda.kodadesk.supportteammember.services.SupportTeamMemberService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/support-team-members")
@Validated
@Tag(name = "Support Team Member", description = "support team membership management API")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class SupportTeamMemberController {
    private final SupportTeamMemberService memberService;

    @GetMapping
    @Operation(summary = "Get members of support team")
    public ResponseEntity<List<SupportTeamMemberResponse>> findByTeam(
            @RequestParam @Positive long supportTeamId,
            @RequestParam(defaultValue = "false") boolean activeOnly) {
        return ResponseEntity.ok(memberService.findByTeam(supportTeamId, activeOnly));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get support team member by id")
    public ResponseEntity<SupportTeamMemberResponse> findById(
            @PathVariable @Positive long id) {
        return ResponseEntity.ok(memberService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Add member to support member team (ADMIN only)")
    public ResponseEntity<SupportTeamMemberResponse> addMember(
            @Valid @RequestBody AddTeamMemberRequest request) {
        SupportTeamMemberResponse created = memberService.addMember(request);

        URI location = UriComponentsBuilder
                .fromPath("/api/support-team-members/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update support team member role's (ADMIN only)")
    public ResponseEntity<SupportTeamMemberResponse> updateRole(
            @PathVariable @Positive long id,
            @Valid @RequestBody UpdateSupportTeamMemberRequest request) {
        return ResponseEntity.ok(memberService.updateRole(id, request));
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activate support team member (ADMIN only)")
    public ResponseEntity<SupportTeamMemberResponse> activate(
            @PathVariable @Positive long id) {
        return ResponseEntity.ok(memberService.activate(id));
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Deactivate support team member (ADMIN only)")
    public ResponseEntity<SupportTeamMemberResponse> deactivate(
            @PathVariable @Positive long id) {
        return ResponseEntity.ok(memberService.deactivate(id));
    }

}
