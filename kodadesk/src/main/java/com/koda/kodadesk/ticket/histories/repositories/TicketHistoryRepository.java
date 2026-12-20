package com.koda.kodadesk.ticket.histories.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodadesk.ticket.histories.models.TicketHistory;

public interface TicketHistoryRepository extends JpaRepository<TicketHistory, Long> {
    @EntityGraph(attributePaths = { "actor" })
    List<TicketHistory> findByTicketIdOrderByCreatedAtAsc(Long ticketId);

    @EntityGraph(attributePaths = { "actor" })
    List<TicketHistory> findByTicketIdOrderByCreatedAtDesc(Long ticketId);
}
