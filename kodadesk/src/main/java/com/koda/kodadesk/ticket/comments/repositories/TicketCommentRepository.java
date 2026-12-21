package com.koda.kodadesk.ticket.comments.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodadesk.ticket.comments.models.TicketComment;

public interface TicketCommentRepository extends JpaRepository<TicketComment, Long> {
    List<TicketComment> findByTicketIdOrderByCreatedAtAsc(Long ticketId);

    List<TicketComment> findByTicketIdAndIsInternalFalseOrderByCreatedAtAsc(Long ticketId);
}
