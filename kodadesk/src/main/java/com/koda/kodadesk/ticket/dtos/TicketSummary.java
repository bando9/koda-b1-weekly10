package com.koda.kodadesk.ticket.dtos;

import java.util.List;

public record TicketSummary(
        long totalTickets,
        List<TicketStatusSummaryResponse> byStatus) {

}
