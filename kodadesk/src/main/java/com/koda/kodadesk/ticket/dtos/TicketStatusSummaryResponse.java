package com.koda.kodadesk.ticket.dtos;

import com.koda.kodadesk.ticket.enums.TicketStatus;

public record TicketStatusSummaryResponse(
        TicketStatus status,
        Long count) {
}
