package com.koda.kodadesk.ticket.models;

import java.time.LocalDateTime;

import com.koda.kodadesk.ticket.enums.TicketPriority;
import com.koda.kodadesk.ticket.enums.TicketStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record Ticket(
                long id,
                @NotNull(message = "ticket number required") String ticketNumber,
                @NotBlank(message = "title is required") @Size(min = 3, max = 150) String title,
                String description,
                @NotBlank(message = "information is required") String information,
                String category,
                @NotNull(message = "priority is required") TicketPriority priority,
                @NotNull(message = "status is required") TicketStatus status,
                LocalDateTime createdAt) {
}
