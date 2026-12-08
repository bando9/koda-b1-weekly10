package com.koda.kodadesk.ticket.controllers;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.koda.kodadesk.ticket.dtos.CreateTicketRequest;
import com.koda.kodadesk.ticket.dtos.TicketPageResponse;
import com.koda.kodadesk.ticket.dtos.TicketResponse;
import com.koda.kodadesk.ticket.dtos.UpdateTicketRequest;
import com.koda.kodadesk.ticket.exceptions.ResourceNotFoundException;
import com.koda.kodadesk.ticket.services.TicketService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;

@RestController
@RequestMapping("/api/tickets")
@Tag(name = "Ticket", description = "Ticket Management API")
public class TicketController {
    private final TicketService service;

    public TicketController(TicketService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get ticket by ID", description = "Get information from ticket by ID")
    public ResponseEntity<TicketResponse> findById(@PathVariable long id) {
        if (id <= 0) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.of(
                service.findById(id)
                        .map(TicketResponse::from));
    }

    @GetMapping
    @Operation(summary = "Get all tickets")
    public ResponseEntity<TicketPageResponse> findAll(
            @RequestParam(defaultValue = "0") @PositiveOrZero long afterId,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        var page = service.findPage(afterId, size);

        var response = TicketPageResponse.from(page);

        return ResponseEntity.ok(response);
    }

    @PostMapping
    @Operation(summary = "Create a new ticket")
    public ResponseEntity<TicketResponse> create(@Valid @RequestBody CreateTicketRequest request) {
        var ticket = service.create(request);

        URI location = UriComponentsBuilder
                .fromPath("/api/tickets/{id}")
                .buildAndExpand(ticket.id())
                .toUri();

        return ResponseEntity.created(location).body(TicketResponse.from(ticket));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update existing ticket")
    public ResponseEntity<TicketResponse> update(
            @PathVariable long id,
            @Valid @RequestBody UpdateTicketRequest request) {
        return service.update(id, request)
                .map(ticket -> ResponseEntity.ok(TicketResponse.from(ticket)))
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with ID " + id));
    }

}
