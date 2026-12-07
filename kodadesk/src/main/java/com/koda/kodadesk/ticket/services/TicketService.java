package com.koda.kodadesk.ticket.services;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.koda.kodadesk.ticket.models.Ticket;
import com.koda.kodadesk.ticket.repositories.TicketRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketService {
    private final TicketRepository repository;

    public Optional<Ticket> findById(long id) {
        validateId(id);

        return repository.findById(id);
    }

    public void validateId(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Ticket ID cannot less than zero");
        }
    }
}
