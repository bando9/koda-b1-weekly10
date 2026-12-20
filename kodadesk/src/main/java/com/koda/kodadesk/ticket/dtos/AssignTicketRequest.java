package com.koda.kodadesk.ticket.dtos;

import jakarta.validation.constraints.NotNull;

public record AssignTicketRequest(
        @NotNull(message = "Agent user ID is required") Long agentUserId,

        @NotNull(message = "Ticket version is required") Long version) {
}
