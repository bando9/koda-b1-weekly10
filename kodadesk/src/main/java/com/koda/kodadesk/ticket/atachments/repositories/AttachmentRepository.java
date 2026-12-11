package com.koda.kodadesk.ticket.atachments.repositories;

import java.util.Optional;
import java.util.UUID;

import com.koda.kodadesk.ticket.atachments.models.TicketAttachment;

public interface AttachmentRepository {
    boolean insertIfAbsent(TicketAttachment attachment);

    Optional<TicketAttachment> findById(UUID fileId);
}
