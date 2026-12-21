package com.koda.kodadesk.ticket.atachments.dtos;

import java.time.Instant;

import com.koda.kodadesk.ticket.atachments.models.TicketAttachment;

public record TicketAttachmentResponse(
        Long id,
        Long ticketId,
        String originalFilename,
        String contentType,
        long fileSize,
        Instant createAt) {

    public static TicketAttachmentResponse from(TicketAttachment attachment) {
        return new TicketAttachmentResponse(
                attachment.getId(),
                attachment.getTicket().getId(),
                attachment.getOriginalFilename(),
                attachment.getContentType(),
                attachment.getFileSize(),
                attachment.getCreatedAt());
    }
}
