package com.koda.kodadesk.ticket.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record TicketActionRequest(
        @NotNull(message = "Version is required") @PositiveOrZero(message = "Version must be zero or positive") Long version) {

}
