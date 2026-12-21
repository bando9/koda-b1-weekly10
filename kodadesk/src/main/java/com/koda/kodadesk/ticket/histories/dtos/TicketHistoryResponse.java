package com.koda.kodadesk.ticket.histories.dtos;

import java.time.Instant;
import java.util.Map;

import com.koda.kodadesk.ticket.histories.models.TicketHistory;

public record TicketHistoryResponse(
        Long id,
        Long ticketId,
        Long actorId,
        String actorUsername,
        String actorFullName,
        String action,
        Map<String, Object> oldValues,
        Map<String, Object> newValues,
        String description,
        Instant createdAt

) {

    public static TicketHistoryResponse from(TicketHistory history) {
        return new TicketHistoryResponse(
                history.getId(),
                history.getTicket().getId(),
                history.getActor().getId(),
                history.getActor().getUsername(),
                history.getActor().getFullName(),
                history.getAction(),
                history.getOldValues(),
                history.getNewValues(),
                history.getDescription(),
                history.getCreatedAt());
    }
}
