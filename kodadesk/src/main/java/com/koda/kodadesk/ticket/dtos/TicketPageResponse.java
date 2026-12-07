package com.koda.kodadesk.ticket.dtos;

import java.util.List;

import com.koda.kodadesk.ticket.models.TicketPage;

public record TicketPageResponse(
        List<TicketResponse> items,
        Long nextCursor,
        boolean hasMore) {
    public static TicketPageResponse from(TicketPage page) {
        List<TicketResponse> items = page.items()
                .stream()
                .map(TicketResponse::from)
                .toList();

        return new TicketPageResponse(items, page.nextCursor(), page.hasMore());
    }
}
