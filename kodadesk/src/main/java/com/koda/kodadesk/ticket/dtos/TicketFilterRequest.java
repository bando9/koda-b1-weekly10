package com.koda.kodadesk.ticket.dtos;

import java.time.OffsetDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import com.koda.kodadesk.ticket.enums.TicketPriority;
import com.koda.kodadesk.ticket.enums.TicketStatus;
import com.koda.kodadesk.ticket.enums.TicketType;

public record TicketFilterRequest(
        String keyword,
        Long categoryId,
        TicketType ticketType,
        TicketPriority priority,
        TicketStatus status,
        Long supportTeamId,
        Long assigneeId,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime createdFrom,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime createdTo) {
}
