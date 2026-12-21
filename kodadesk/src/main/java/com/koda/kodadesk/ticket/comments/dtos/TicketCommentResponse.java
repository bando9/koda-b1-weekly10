package com.koda.kodadesk.ticket.comments.dtos;

import java.time.Instant;

import com.koda.kodadesk.ticket.comments.models.TicketComment;

public record TicketCommentResponse(
        Long id,
        Long ticketId,
        Long authorId,
        String authorUsername,
        String authorFullName,
        String content,
        boolean isInternal,
        Instant createdAt) {
    public static TicketCommentResponse from(TicketComment comment) {
        return new TicketCommentResponse(
                comment.getId(),
                comment.getTicket().getId(),
                comment.getAuthor().getId(),
                comment.getAuthor().getUsername(),
                comment.getAuthor().getFullName(),
                comment.getContent(),
                comment.isInternal(),
                comment.getCreatedAt());
    }
}
