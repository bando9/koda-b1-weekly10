package com.koda.kodadesk.ticket.dtos;

import java.time.Instant;

import com.koda.kodadesk.ticket.enums.TicketPriority;
import com.koda.kodadesk.ticket.enums.TicketStatus;
import com.koda.kodadesk.ticket.enums.TicketType;
import com.koda.kodadesk.ticket.models.Ticket;

public record TicketSummaryResponse(
        Long id,
        String ticketNumber,
        String title,
        TicketType ticketType,
        TicketPriority priority,
        TicketStatus status,
        String categoryName,
        String supportTeamName,
        String requesterName,
        String assigneeName,
        Long version,
        Instant createdAt) {
    public static TicketSummaryResponse from(Ticket ticket) {
        return new TicketSummaryResponse(
                ticket.getId(),
                ticket.getTicketNumber(),
                ticket.getTitle(),
                ticket.getTicketType(),
                ticket.getPriority(),
                ticket.getStatus(),
                ticket.getCategory().getName(),
                ticket.getSupportTeam().getName(),
                ticket.getRequester().getFullName(),
                ticket.getAssignee() != null ? ticket.getAssignee().getFullName() : null,
                ticket.getVersion(),
                ticket.getCreatedAt());
    }
}
