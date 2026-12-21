package com.koda.kodadesk.ticket.histories.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.koda.kodadesk.auth.models.User;
import com.koda.kodadesk.auth.security.CurrentUserProvider;
import com.koda.kodadesk.ticket.histories.dtos.TicketHistoryResponse;
import com.koda.kodadesk.ticket.histories.repositories.TicketHistoryRepository;
import com.koda.kodadesk.ticket.services.TicketQueryService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/tickets/{ticketId}/histories")
@Validated
@Tag(name = "Ticket History", description = "Ticket audit trail API")
@SecurityRequirement(name = "bearerAuth")
public class TicketHistoryController {
    private final TicketHistoryRepository historyRepository;
    private final TicketQueryService ticketQueryService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping
    @Operation(summary = "Get history ticket")
    public ResponseEntity<List<TicketHistoryResponse>> findByTicketId(
            @PathVariable @Positive long ticketId) {
        User currentUser = currentUserProvider.getCurrentUser();
        ticketQueryService.findById(ticketId, currentUser);

        List<TicketHistoryResponse> response = historyRepository
                .findByTicketIdOrderByCreatedAtAsc(ticketId)
                .stream()
                .map(TicketHistoryResponse::from)
                .toList();

        return ResponseEntity.ok(response);
    }

}
