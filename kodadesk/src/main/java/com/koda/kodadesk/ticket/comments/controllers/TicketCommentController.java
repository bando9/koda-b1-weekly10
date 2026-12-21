package com.koda.kodadesk.ticket.comments.controllers;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.koda.kodadesk.auth.models.User;
import com.koda.kodadesk.auth.security.CurrentUserProvider;
import com.koda.kodadesk.ticket.comments.dtos.CreateCommentRequest;
import com.koda.kodadesk.ticket.comments.dtos.TicketCommentResponse;
import com.koda.kodadesk.ticket.comments.services.TicketCommentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tickets/{ticketId}/comments")
@RequiredArgsConstructor
@Validated
@Tag(name = "Ticket Comment", description = "Ticket comment management API")
@SecurityRequirement(name = "bearerAuth")
public class TicketCommentController {
    private final TicketCommentService commentService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping
    @Operation(summary = "Get all comments of a ticket")
    public ResponseEntity<List<TicketCommentResponse>> findAll(
            @PathVariable @Positive long ticketId) {
        User currentUser = currentUserProvider.getCurrentUser();
        return ResponseEntity.ok(commentService.findByTicketId(ticketId, currentUser));
    }

    @PostMapping
    @Operation(summary = "Add comment or internal note to a ticket")
    public ResponseEntity<TicketCommentResponse> create(
            @PathVariable @Positive long ticketId,
            @Valid @RequestBody CreateCommentRequest request) {
        User currentUser = currentUserProvider.getCurrentUser();
        TicketCommentResponse created = commentService.create(
                ticketId,
                request,
                currentUser);

        URI location = UriComponentsBuilder
                .fromPath("/api/tickets/{ticketId}/comments/{commentId}")
                .buildAndExpand(ticketId, created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

}
