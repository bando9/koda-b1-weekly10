package com.koda.kodadesk.ticket.models;

import java.util.List;

public record TicketPage(List<Ticket> items, int page, int size, long totalElements, int totalPages) {
    public TicketPage {
        items = items == null ? List.of() : List.copyOf(items);
    }

    public boolean hasNext() {
        return page < totalPages;
    }
}
