package com.koda.kodadesk.ticket.atachments.dtos;

import java.time.Instant;
import java.util.UUID;

import com.koda.kodadesk.ticket.atachments.models.TicketAttachment;

public record TicketAttachmentResponse(
        UUID id,
        long ticketId,
        String originalFilename,
        String contentType,
        long fileSize,
        Instant createAt) {

    public static TicketAttachmentResponse from(TicketAttachment attachment) {
        return new TicketAttachmentResponse(attachment.id(), attachment.ticketId(), attachment.originalFilename(),
                attachment.contentType(), attachment.fileSize(), attachment.createAt());
    }
}
