package com.koda.kodadesk.ticket.dtos;

import java.time.LocalDateTime;

import com.koda.kodadesk.ticket.enums.TicketPriority;
import com.koda.kodadesk.ticket.enums.TicketStatus;
import com.koda.kodadesk.ticket.models.Ticket;

public record TicketResponse(
        long id,
        String ticketNumber,
        String title,
        String description,
        String information,
        String category,
        TicketPriority priority,
        TicketStatus status,
        LocalDateTime createdAt) {
    public static TicketResponse from(Ticket ticket) {
        return new TicketResponse(ticket.id(), ticket.ticketNumber(), ticket.title(), ticket.description(),
                ticket.information(), ticket.category(), ticket.priority(), ticket.status(), ticket.createdAt());
    }
}
