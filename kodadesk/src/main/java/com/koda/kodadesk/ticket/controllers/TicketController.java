package com.koda.kodadesk.ticket.controllers;

import java.net.URI;
import java.time.Instant;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.koda.kodadesk.auth.enums.RoleCode;
import com.koda.kodadesk.auth.models.User;
import com.koda.kodadesk.auth.security.CurrentUserProvider;
import com.koda.kodadesk.ticket.dtos.AssignTicketRequest;
import com.koda.kodadesk.ticket.dtos.CancelTicketRequest;
import com.koda.kodadesk.ticket.dtos.CreateTicketRequest;
import com.koda.kodadesk.ticket.dtos.HoldTicketRequest;
import com.koda.kodadesk.ticket.dtos.PageResponse;
import com.koda.kodadesk.ticket.dtos.ResolveTicketRequest;
import com.koda.kodadesk.ticket.dtos.TicketActionRequest;
import com.koda.kodadesk.ticket.dtos.TicketResponse;
import com.koda.kodadesk.ticket.dtos.TicketSummary;
import com.koda.kodadesk.ticket.dtos.TicketSummaryResponse;
import com.koda.kodadesk.ticket.enums.TicketPriority;
import com.koda.kodadesk.ticket.enums.TicketStatus;
import com.koda.kodadesk.ticket.enums.TicketType;
import com.koda.kodadesk.ticket.models.Ticket;
import com.koda.kodadesk.ticket.services.TicketQueryService;
import com.koda.kodadesk.ticket.services.TicketService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/tickets")
@Tag(name = "Ticket", description = "Ticket Management API")
@SecurityRequirement(name = "bearerAuth")
@Validated
public class TicketController {
    private final TicketService ticketService;
    private final TicketQueryService ticketQueryService;
    private final CurrentUserProvider currentUserProvider;

    // get by id
    @GetMapping("/{id}")
    @Operation(summary = "Get ticket by ID", description = "Get information from ticket by ID")
    public ResponseEntity<TicketResponse> findById(
            @PathVariable @Positive long id) {

        User currentUser = currentUserProvider.getCurrentUser();
        Ticket ticket = ticketQueryService.findById(id, currentUser);
        return ResponseEntity.ok(TicketResponse.from(ticket));
    }

    // get all
    @GetMapping
    @Operation(summary = "Search and filter tickets with pagination", description = "Get all tickets with search, filter, sort & pagination")
    public ResponseEntity<PageResponse<TicketSummaryResponse>> getTickets(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) TicketType ticketType,
            @RequestParam(required = false) TicketPriority priority,
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) Long supportTeamId,
            @RequestParam(required = false) Long assigneeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant createdFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant createdTo,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(defaultValue = "1") @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {

        User currentUser = currentUserProvider.getCurrentUser();
        PageResponse<TicketSummaryResponse> responses = ticketQueryService.search(search, categoryId, ticketType,
                priority, status,
                supportTeamId, assigneeId, createdFrom, createdTo,
                sortBy, sortDir, page, size, currentUser);

        return ResponseEntity.ok(responses);
    }

    // create
    @PostMapping
    @PreAuthorize("hasRole('REQUESTER')")
    @Operation(summary = "Create a new ticket")
    public ResponseEntity<TicketResponse> create(
            @Valid @RequestBody CreateTicketRequest request) {
        User requester = currentUserProvider.requireRole(RoleCode.REQUESTER);
        Ticket ticket = ticketService.create(request, requester);

        URI location = UriComponentsBuilder
                .fromPath("/api/tickets/{id}")
                .buildAndExpand(ticket.getId())
                .toUri();

        return ResponseEntity.created(location).body(TicketResponse.from(ticket));
    }

    // assign
    @PatchMapping("/{id}/assign")
    @Operation(summary = "Assign or reassign ticket to an active agent in the support team")
    @PreAuthorize("hasAnyRole('SUPERVISOR', 'ADMIN')")
    public ResponseEntity<TicketResponse> assignTicket(
            @PathVariable @Positive long id,
            @Valid @RequestBody AssignTicketRequest request) {

        User supervisorOrAdmin = currentUserProvider.requireAnyRole(RoleCode.SUPERVISOR, RoleCode.ADMIN);

        Ticket updated = ticketService.assign(id, request.agentUserId(), request.version(), supervisorOrAdmin);
        return ResponseEntity.ok(TicketResponse.from(updated));
    }

    @PatchMapping("/{id}/start")
    @PreAuthorize("hasRole('AGENT')")
    @Operation(summary = "Start working on an assigned ticket (AGENT only)")
    public ResponseEntity<TicketResponse> startWorking(
            @PathVariable @Positive long id,
            @Valid @RequestBody TicketActionRequest request) {
        User agent = currentUserProvider.requireRole(RoleCode.AGENT);
        Ticket updated = ticketService.startWorking(id, request.version(), agent);
        return ResponseEntity.ok(TicketResponse.from(updated));
    }

    @PatchMapping("/{id}/hold")
    @PreAuthorize("hasRole('AGENT')")
    @Operation(summary = "Put an IN_PROGRESS ticket on hold (AGENT only)")
    public ResponseEntity<TicketResponse> hold(
            @PathVariable @Positive long id,
            @Valid @RequestBody HoldTicketRequest request) {
        User agent = currentUserProvider.requireRole(RoleCode.AGENT);
        Ticket updated = ticketService.hold(id, request.reason(), request.version(), agent);
        return ResponseEntity.ok(TicketResponse.from(updated));
    }

    @PatchMapping("/{id}/continue")
    @PreAuthorize("hasRole('AGENT')")
    @Operation(summary = "Resume working on a PENDING ticket (AGENT only)")
    public ResponseEntity<TicketResponse> continueWorking(
            @PathVariable @Positive long id,
            @Valid @RequestBody TicketActionRequest request) {
        User agent = currentUserProvider.requireRole(RoleCode.AGENT);
        Ticket updated = ticketService.continueWorking(id, request.version(), agent);
        return ResponseEntity.ok(TicketResponse.from(updated));
    }

    @PatchMapping("/{id}/resolve")
    @PreAuthorize("hasRole('AGENT')")
    @Operation(summary = "Resolve an IN_PROGRESS ticket with summary (AGENT only)")
    public ResponseEntity<TicketResponse> resolve(
            @PathVariable @Positive long id,
            @Valid @RequestBody ResolveTicketRequest request) {
        User agent = currentUserProvider.requireRole(RoleCode.AGENT);
        Ticket updated = ticketService.resolve(id, request.resolutionSummary(), request.version(), agent);
        return ResponseEntity.ok(TicketResponse.from(updated));
    }

    @PatchMapping("/{id}/reopen")
    @PreAuthorize("hasRole('REQUESTER')")
    @Operation(summary = "Reopen a RESOLVED ticket (REQUESTER owner only)")
    public ResponseEntity<TicketResponse> reopen(
            @PathVariable @Positive long id,
            @Valid @RequestBody TicketActionRequest request) {
        User requester = currentUserProvider.requireRole(RoleCode.REQUESTER);
        Ticket updated = ticketService.reopen(id, request.version(), requester);
        return ResponseEntity.ok(TicketResponse.from(updated));
    }

    @PatchMapping("/{id}/confirm")
    @PreAuthorize("hasRole('REQUESTER')")
    @Operation(summary = "Confirm resolution and close ticket (REQUESTER owner only)")
    public ResponseEntity<TicketResponse> confirmResolution(
            @PathVariable @Positive long id,
            @Valid @RequestBody TicketActionRequest request) {
        User requester = currentUserProvider.requireRole(RoleCode.REQUESTER);
        Ticket updated = ticketService.confirmResolution(id, request.version(), requester);
        return ResponseEntity.ok(TicketResponse.from(updated));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('REQUESTER', 'SUPERVISOR', 'ADMIN')")
    @Operation(summary = "Cancel a ticket (REQUESTER for OPEN; SUPERVISOR/ADMIN for OPEN & IN_PROGRESS)")
    public ResponseEntity<TicketResponse> cancel(
            @PathVariable @Positive long id,
            @Valid @RequestBody CancelTicketRequest request) {
        User actor = currentUserProvider.requireAnyRole(RoleCode.REQUESTER, RoleCode.SUPERVISOR, RoleCode.ADMIN);
        Ticket updated = ticketService.cancel(id, request.reason(), request.version(), actor);
        return ResponseEntity.ok(TicketResponse.from(updated));
    }

    @GetMapping("/summary")
    @Operation(summary = "Get ticket count summary grouped by status based on user scope")
    public ResponseEntity<TicketSummary> summary() {
        User currentUser = currentUserProvider.getCurrentUser();
        return ResponseEntity.ok(ticketQueryService.getSummary(currentUser));
    }
}
