package com.koda.kodadesk.ticket.dtos;

import jakarta.validation.constraints.NotNull;

public record CancelTicketRequest(
        String cancellationReason,

        @NotNull(message = "Ticket version is required") Long version) {
}
