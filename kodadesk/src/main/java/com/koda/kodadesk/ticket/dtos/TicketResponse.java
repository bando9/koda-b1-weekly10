package com.koda.kodadesk.ticket.dtos;

import java.time.Instant;

import com.koda.kodadesk.ticket.enums.TicketPriority;
import com.koda.kodadesk.ticket.enums.TicketStatus;
import com.koda.kodadesk.ticket.enums.TicketType;
import com.koda.kodadesk.ticket.models.Ticket;

public record TicketResponse(
        Long id,
        String ticketNumber,
        String title,
        String description,
        TicketType ticketType,
        TicketPriority priority,
        TicketStatus status,
        Long version,
        CategoryInfo category,
        SupportTeamInfo supportTeam,
        UserInfo requester,
        UserInfo assignee,
        String pendingReason,
        String resolutionSummary,
        String cancellationReason,
        Instant assignedAt,
        Instant startedAt,
        Instant resolvedAt,
        Instant closedAt,
        Instant cancelledAt,
        Instant createdAt,
        Instant updatedAt) {
    public record CategoryInfo(Long id, String code, String name) {
    }

    public record SupportTeamInfo(Long id, String code, String name) {
    }

    public record UserInfo(Long id, String username, String fullName) {
    }

    public static TicketResponse from(Ticket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getTicketNumber(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getTicketType(),
                ticket.getPriority(),
                ticket.getStatus(),
                ticket.getVersion(),
                new CategoryInfo(
                        ticket.getCategory().getId(),
                        ticket.getCategory().getCode(),
                        ticket.getCategory().getName()),
                new SupportTeamInfo(
                        ticket.getSupportTeam().getId(),
                        ticket.getSupportTeam().getCode(),
                        ticket.getSupportTeam().getName()),
                new UserInfo(
                        ticket.getRequester().getId(),
                        ticket.getRequester().getUsername(),
                        ticket.getRequester().getFullName()),
                ticket.getAssignee() != null
                        ? new UserInfo(
                                ticket.getAssignee().getId(),
                                ticket.getAssignee().getUsername(),
                                ticket.getAssignee().getFullName())
                        : null,
                ticket.getPendingReason(),
                ticket.getResolutionSummary(),
                ticket.getCancellationReason(),
                ticket.getAssignedAt(),
                ticket.getStartedAt(),
                ticket.getResolvedAt(),
                ticket.getClosedAt(),
                ticket.getCancelledAt(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt());
    }
}
