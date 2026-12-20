package com.koda.kodadesk.ticket.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record HoldTicketRequest(
        @NotBlank(message = "Pending reason is required") String pendingReason,

        @NotNull(message = "Ticket version is required") Long version) {
}
