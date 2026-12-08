package com.koda.kodadesk.ticket.dtos;

import com.koda.kodadesk.ticket.enums.TicketPriority;
import com.koda.kodadesk.ticket.enums.TicketStatus;

public record UpdateTicketRequest(
        String title,
        String description,
        String information,
        String category,
        TicketPriority priority,
        TicketStatus status

) {
    public UpdateTicketRequest {
        title = title != null ? title.strip() : null;
        description = description != null ? description.strip() : null;
        information = information != null ? information.strip() : null;
        category = category != null ? category.strip() : null;
    }
}
