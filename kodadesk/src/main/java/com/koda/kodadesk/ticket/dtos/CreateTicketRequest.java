package com.koda.kodadesk.ticket.dtos;

import com.koda.kodadesk.ticket.enums.TicketPriority;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateTicketRequest(
                @NotBlank(message = "Title is required") @Size(min = 3, max = 150, message = "Title must be 3-150 characters") String title,
                String description,
                @NotBlank(message = "Reported information is required") String information,
                @NotBlank(message = "Category is required") String category,
                @NotNull(message = "Priority is required") TicketPriority priority) {

}
