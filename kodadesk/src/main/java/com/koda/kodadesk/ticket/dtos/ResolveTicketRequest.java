package com.koda.kodadesk.ticket.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ResolveTicketRequest(
        @NotBlank(message = "Resolution summary is required") String resolutionSummary,

        @NotNull(message = "Ticket version is required") Long version) {
}