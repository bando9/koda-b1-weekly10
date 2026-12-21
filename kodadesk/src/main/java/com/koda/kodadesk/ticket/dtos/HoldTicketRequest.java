package com.koda.kodadesk.ticket.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record HoldTicketRequest(
                @NotNull(message = "Version is required") @PositiveOrZero(message = "Version cannot less than 0") Long version,

                @NotBlank(message = "Pending reason is required") @Size(max = 1000, message = "Pending reason maksimal 1000 characters") String reason) {
}
