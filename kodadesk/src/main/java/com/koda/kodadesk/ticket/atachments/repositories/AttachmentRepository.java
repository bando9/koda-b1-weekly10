package com.koda.kodadesk.ticket.atachments.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodadesk.ticket.atachments.models.TicketAttachment;

public interface AttachmentRepository extends JpaRepository<TicketAttachment, Long> {
    @EntityGraph(attributePaths = { "ticket", "ticket.requester", "ticket.supportTeam", "comment", "uploadedBy" })
    Optional<TicketAttachment> findWithAccessInfoById(Long id);

    List<TicketAttachment> findAllByTicketIdOrderByCreatedAtAsc(Long ticketId);
}
