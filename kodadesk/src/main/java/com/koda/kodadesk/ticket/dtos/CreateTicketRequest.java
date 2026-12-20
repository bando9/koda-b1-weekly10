package com.koda.kodadesk.ticket.dtos;

import com.koda.kodadesk.ticket.enums.TicketPriority;
import com.koda.kodadesk.ticket.enums.TicketType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateTicketRequest(
        @NotNull(message = "Category ID is required") @Positive(message = "Category ID must be a positive number") Long categoryId,

        @NotBlank(message = "Title is required") @Size(max = 200, message = "Title must not exceed 200 characters") String title,

        @NotBlank(message = "Description is required") @Size(max = 5000, message = "Description must not exceed 5000 characters") String description,

        @NotNull(message = "Ticket type is required") TicketType ticketType,

        @NotNull(message = "Priority is required") TicketPriority priority) {
}
