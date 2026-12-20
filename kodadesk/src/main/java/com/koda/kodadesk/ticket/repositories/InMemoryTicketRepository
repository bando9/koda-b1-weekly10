package com.koda.kodadesk.ticket.repositories;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import com.koda.kodadesk.ticket.enums.TicketPriority;
import com.koda.kodadesk.ticket.enums.TicketStatus;
import com.koda.kodadesk.ticket.models.Ticket;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Repository
public class InMemoryTicketRepository implements TicketRepository {
    private static final Logger log = LoggerFactory.getLogger(InMemoryTicketRepository.class);
    private final ConcurrentNavigableMap<Long, Ticket> tickets = new ConcurrentSkipListMap<>(
            Map.of(
                    1L, new Ticket(1L, "KD-202612-0001", "ticket dummy #1", "desc null", "info null", "Hardware",
                            TicketPriority.LOW, TicketStatus.OPEN, LocalDateTime.now()),
                    2L, new Ticket(2L, "KD-202612-0002", "ticket dummy #2", "desc null", "info null", "Hardware",
                            TicketPriority.LOW, TicketStatus.OPEN, LocalDateTime.now()),
                    3L, new Ticket(3L, "KD-202612-0003", "ticket dummy #3", "desc null", "info null", "Software",
                            TicketPriority.LOW, TicketStatus.OPEN, LocalDateTime.now()),
                    4L, new Ticket(4L, "KD-202612-0004", "ticket dummy #4", "desc null", "info null", "Network",
                            TicketPriority.HIGH, TicketStatus.IN_PROGRESS, LocalDateTime.now()),
                    5L, new Ticket(5L, "KD-202612-0005", "ticket dummy #5", "desc null", "info null", "General Inquiry",
                            TicketPriority.LOW, TicketStatus.OPEN, LocalDateTime.now())));

    private final AtomicLong lastId = new AtomicLong(tickets.lastKey());

    @PostConstruct
    void insertSeedData() {
        log.info("Ticket repository initialized with {} tickets", tickets.size());
    }

    @PreDestroy
    public void shutdown() {
        log.info("Ticker repository shutting down");
    }

    @Override
    public Optional<Ticket> findById(long id) {
        return Optional.ofNullable(tickets.get(id));
    }

    @Override
    public List<Ticket> findAfter(long afterId, int limit) {
        if (afterId < 0 || limit < 1 || limit > 101) {
            throw new IllegalArgumentException("invalid pagination parameter");
        }

        return tickets.tailMap(afterId, false)
                .values()
                .stream()
                .limit(limit)
                .toList();
    }

    @Override
    public Ticket create(String title, String description, TicketPriority priority, TicketStatus status,
            LocalDateTime createdAt) {
        Ticket ticket;

        do {
            long id = lastId.incrementAndGet();
            ticket = new Ticket(id, generateTicketNumber(), title, description, title, description, priority, status,
                    LocalDateTime.now());
        } while (!insertIfAbsent(ticket));

        return ticket;
    }

    @Override
    public boolean insertIfAbsent(Ticket ticket) {
        Objects.requireNonNull(ticket, "Ticket is required");

        boolean inserted = tickets.putIfAbsent(ticket.id(), ticket) == null;

        if (inserted) {
            lastId.accumulateAndGet(ticket.id(), Math::max);
        }

        return inserted;
    }

    @Override
    public Optional<Ticket> update(Ticket ticket) {
        Objects.requireNonNull(ticket, "Ticket is required");

        Ticket previous = tickets.replace(ticket.id(), ticket);

        return previous == null
                ? Optional.empty()
                : Optional.of(ticket);
    }

    @Override
    public boolean deleteById(long id) {
        return tickets.remove(id) != null;
    }

    @Override
    public List<Ticket> findAll() {
        return new ArrayList<>(tickets.values());
    }

    private String generateTicketNumber() {
        return "KD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

}
