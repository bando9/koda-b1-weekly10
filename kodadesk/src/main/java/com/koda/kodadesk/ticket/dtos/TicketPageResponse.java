package com.koda.kodadesk.ticket.dtos;

import java.util.List;

import com.koda.kodadesk.ticket.models.TicketPage;

public record TicketPageResponse(
        List<TicketResponse> items,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean hasNext) {
    public static TicketPageResponse from(TicketPage ticketPage) {
        List<TicketResponse> items = ticketPage.items()
                .stream()
                .map(TicketResponse::from)
                .toList();

        return new TicketPageResponse(
                items,
                ticketPage.page(),
                ticketPage.size(),
                ticketPage.totalElements(),
                ticketPage.totalPages(),
                ticketPage.hasNext());
    }
}
