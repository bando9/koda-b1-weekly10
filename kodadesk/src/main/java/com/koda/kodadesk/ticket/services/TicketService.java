package com.koda.kodadesk.ticket.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.koda.kodadesk.ticket.dtos.CreateTicketRequest;
import com.koda.kodadesk.ticket.dtos.UpdateTicketRequest;
import com.koda.kodadesk.ticket.enums.TicketStatus;
import com.koda.kodadesk.ticket.exceptions.InvalidTicketRequestException;
import com.koda.kodadesk.ticket.exceptions.ResourceNotFoundException;
import com.koda.kodadesk.ticket.models.Ticket;
import com.koda.kodadesk.ticket.models.TicketPage;
import com.koda.kodadesk.ticket.repositories.TicketRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketService {
    private final TicketRepository repository;
    private final int MAX_PAGE_SIZE = 100;

    public Optional<Ticket> findById(long id) {
        validateId(id);

        return repository.findById(id);
    }

    public TicketPage findPage(long afterId, int size) {
        if (afterId < 0) {
            throw new InvalidTicketRequestException("ID cannot be negative");
        }

        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new InvalidTicketRequestException("Page size must be between 1 and 100");
        }

        List<Ticket> results = repository.findAfter(afterId, size + 1);

        boolean hasMore = results.size() > size;

        List<Ticket> items = hasMore ? results.subList(0, size) : results;

        Long nextCursor = hasMore ? items.getLast().id() : null;

        return new TicketPage(items, nextCursor);
    }

    public Ticket create(CreateTicketRequest request) {
        String normalizedTitle = normalizedString(request.title());

        return repository.create(normalizedTitle, request.description(), request.priority(), TicketStatus.OPEN,
                LocalDateTime.now());
    }

    public Optional<Ticket> update(
            long id, UpdateTicketRequest request) {

        validateId(id);

        Ticket existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with ID" + id));

        if (existing.status() == TicketStatus.CLOSED && request.status() == TicketStatus.OPEN) {
            throw new IllegalArgumentException("Cannot reopen a closed ticket");
        }

        Ticket replacement = new Ticket(existing.id(), existing.ticketNumber(), request.title(), request.description(),
                request.information(), request.category(), request.priority(), request.status(), existing.createdAt());

        return repository.update(replacement);
    }

    // *Helpers
    public void validateId(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Ticket ID cannot less than zero");
        }
    }

    public String normalizedString(String name) {
        return name == null ? null : name.strip();
    }
}
