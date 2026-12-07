package com.koda.kodadesk.ticket.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.koda.kodadesk.ticket.dtos.TicketPageResponse;
import com.koda.kodadesk.ticket.dtos.TicketResponse;
import com.koda.kodadesk.ticket.services.TicketService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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

}
