package com.koda.kodadesk.ticket.histories.services;

import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodadesk.auth.models.User;
import com.koda.kodadesk.ticket.histories.models.TicketHistory;
import com.koda.kodadesk.ticket.histories.repositories.TicketHistoryRepository;
import com.koda.kodadesk.ticket.models.Ticket;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketHistoryService {
    private final TicketHistoryRepository repository;

    @Transactional(propagation = Propagation.MANDATORY)
    public void recordHistory(
            Ticket ticket,
            User actor,
            String action,
            Map<String, Object> oldValues,
            Map<String, Object> newValues,
            String description) {
        TicketHistory history = new TicketHistory(ticket, actor, action, oldValues, newValues, description);
        repository.save(history);
    }
}
