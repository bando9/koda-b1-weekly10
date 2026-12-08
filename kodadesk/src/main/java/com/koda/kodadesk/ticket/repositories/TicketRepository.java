package com.koda.kodadesk.ticket.repositories;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.koda.kodadesk.ticket.enums.TicketPriority;
import com.koda.kodadesk.ticket.enums.TicketStatus;
import com.koda.kodadesk.ticket.models.Ticket;

public interface TicketRepository {
    List<Ticket> findAll();

    Optional<Ticket> findById(long id);

    List<Ticket> findAfter(long afterId, int limit);

    Ticket create(String title, String description, TicketPriority priority, TicketStatus status,
            LocalDateTime createdAt);

    boolean insertIfAbsent(Ticket ticket);

    Optional<Ticket> update(Ticket ticket);

    boolean deleteById(long id);
}
