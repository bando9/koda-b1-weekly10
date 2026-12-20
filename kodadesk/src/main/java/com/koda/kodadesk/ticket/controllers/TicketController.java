package com.koda.kodadesk.ticket.controllers;

import java.net.URI;
import java.time.Instant;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.koda.kodadesk.auth.enums.RoleCode;
import com.koda.kodadesk.auth.models.User;
import com.koda.kodadesk.common.security.CurrentUserProvider;
import com.koda.kodadesk.ticket.dtos.AssignTicketRequest;
import com.koda.kodadesk.ticket.dtos.CreateTicketRequest;
import com.koda.kodadesk.ticket.dtos.PageResponse;
import com.koda.kodadesk.ticket.dtos.TicketResponse;
import com.koda.kodadesk.ticket.dtos.TicketSummaryResponse;
import com.koda.kodadesk.ticket.enums.TicketPriority;
import com.koda.kodadesk.ticket.enums.TicketStatus;
import com.koda.kodadesk.ticket.enums.TicketType;
import com.koda.kodadesk.ticket.models.Ticket;
import com.koda.kodadesk.ticket.services.TicketQueryService;
import com.koda.kodadesk.ticket.services.TicketService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/tickets")
@Tag(name = "Ticket", description = "Ticket Management API")
public class TicketController {
    private final TicketService ticketService;
    private final TicketQueryService ticketQueryService;
    private final CurrentUserProvider currentUserProvider;

    // get by id
    @GetMapping("/{id}")
    @Operation(summary = "Get ticket by ID", description = "Get information from ticket by ID")
    public ResponseEntity<TicketResponse> findById(
            @RequestHeader("X-User-Id") Long currentUserId,
            @PathVariable long id) {
        if (id <= 0) {
            return ResponseEntity.badRequest().build();
        }
        User currentUser = currentUserProvider.getCurrentUser(currentUserId);
        Ticket ticket = ticketQueryService.findById(id, currentUser);
        return ResponseEntity.ok(TicketResponse.from(ticket));
    }

    // get all
    @GetMapping
    @Operation(summary = "Search and filter tickets with pagination", description = "Get all tickets with search, filter, sort & pagination")
    public ResponseEntity<PageResponse<TicketSummaryResponse>> getTickets(
            @RequestHeader("X-User-Id") Long currentUserId,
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

        User currentUser = currentUserProvider.getCurrentUser(currentUserId);
        PageResponse<TicketSummaryResponse> responses = ticketQueryService.search(search, categoryId, ticketType,
                priority, status,
                supportTeamId, assigneeId, createdFrom, createdTo,
                sortBy, sortDir, page, size, currentUser);

        return ResponseEntity.ok(responses);
        // var ticketPage = service.findPage(search, filter, priority, status, sortBy,
        // sortDir, page, size);
        // return ResponseEntity.ok(TicketPageResponse.from(ticketPage));

    }

    // create
    @PostMapping
    @Operation(summary = "Create a new ticket")
    public ResponseEntity<TicketResponse> create(
            @RequestHeader("X-User-Id") Long currentUserId,
            @Valid @RequestBody CreateTicketRequest request) {
        User requester = currentUserProvider.getCurrentUser(currentUserId);
        currentUserProvider.requireRole(requester, RoleCode.REQUESTER);

        var ticket = ticketService.create(request, requester);

        URI location = UriComponentsBuilder
                .fromPath("/api/tickets/{id}")
                .buildAndExpand(ticket.getId())
                .toUri();

        return ResponseEntity.created(location).body(TicketResponse.from(ticket));
    }

    // assign
    @PatchMapping("/{id}/assign")
    @Operation(summary = "Assign or reassign ticket to an active agent in the support team")
    public ResponseEntity<TicketResponse> assignTicket(
            @RequestHeader("X-User-Id") Long currentUserId,
            @PathVariable long id,
            @Valid @RequestBody AssignTicketRequest request) {

        User supervisor = currentUserProvider.getCurrentUser(currentUserId);
        currentUserProvider.requireAnyRole(supervisor, RoleCode.SUPERVISOR, RoleCode.ADMIN);

        Ticket updated = ticketService.assign(id, request.agentUserId(), request.version(), supervisor);
        return ResponseEntity.ok(TicketResponse.from(updated));
    }

    // // delete
    // @DeleteMapping("/{id}")
    // @Operation(summary = "Delete by ID")
    // public ResponseEntity<Void> delete(
    // @PathVariable("id") @Positive long id) {
    // boolean deleted = service.deleteById(id);
    // if (!deleted) {
    // throw new ResourceNotFoundException("id:" + id);
    // }

    // return deleted ? ResponseEntity.noContent().build() :
    // ResponseEntity.notFound().build();
    // }

}
