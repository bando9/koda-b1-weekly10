package com.koda.kodadesk.ticket.services;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.koda.kodadesk.common.aspect.TrackExecutionTime;
import com.koda.kodadesk.ticket.config.TicketProperties;
import com.koda.kodadesk.ticket.dtos.CreateTicketRequest;
import com.koda.kodadesk.ticket.dtos.UpdateTicketRequest;
import com.koda.kodadesk.ticket.enums.TicketPriority;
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
    private final TicketProperties properties;
    // private final int MAX_PAGE_SIZE = 100;

    public Optional<Ticket> findByIdViaSelfInvocation(long id) {
        return this.findById(id);
    }

    @TrackExecutionTime
    public Optional<Ticket> findById(long id) {
        validateId(id);

        return repository.findById(id);
    }

    @TrackExecutionTime
    public TicketPage findPage(
            String search,
            String category,
            TicketPriority priority,
            TicketStatus status,
            String sortBy,
            String sortDir,
            int page,
            int size) {
        if (page < 1) {
            throw new InvalidTicketRequestException("Page index cannot be negative");
        }

        if (size < 1 || size > properties.maxPageSize()) {
            throw new InvalidTicketRequestException("Page size must be between 1 and 100");
        }

        List<Ticket> filteredAndSorted = findFiltered(search, category, priority, status, sortBy, sortDir);

        long totalElements = filteredAndSorted.size();
        int totalPages = totalElements == 0 ? 0 : (int) Math.ceil((double) totalElements / size);

        List<Ticket> items = filteredAndSorted.stream()
                .skip((long) (page - 1) * size)
                .limit(size)
                .toList();
        return new TicketPage(items, page, size, totalElements, totalPages);
    }

    @TrackExecutionTime
    public Ticket create(CreateTicketRequest request) {
        String normalizedTitle = normalizedString(request.title());

        return repository.create(normalizedTitle, request.description(), request.priority(), TicketStatus.OPEN,
                LocalDateTime.now());
    }

    @TrackExecutionTime
    public Optional<Ticket> update(
            long id, UpdateTicketRequest request) {

        validateId(id);

        Ticket existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with ID" + id));

        if (existing.status() == TicketStatus.CLOSED && request.status() == TicketStatus.OPEN) {
            throw new InvalidTicketRequestException("Cannot reopen a closed ticket");
        }

        Ticket replacement = new Ticket(existing.id(), existing.ticketNumber(), request.title(), request.description(),
                request.information(), request.category(), request.priority(), request.status(), existing.createdAt());

        return repository.update(replacement);
    }

    // Delete
    @TrackExecutionTime
    public boolean deleteById(long id) {
        validateId(id);
        return repository.deleteById(id);
    }

    // *Helpers
    public List<Ticket> findFiltered(
            String search,
            String category,
            TicketPriority priority,
            TicketStatus status,
            String sortBy,
            String sortDir) {
        String keyword = (search == null || search.isBlank() ? null : search.strip().toLowerCase());
        Comparator<Ticket> comparator = resolveComparator(sortBy, sortDir);

        return repository.findAll().stream()
                .filter(t -> keyword == null
                        || containtsIgnoreCase(t.ticketNumber(), keyword)
                        || containtsIgnoreCase(t.title(), keyword)
                        || containtsIgnoreCase(t.description(), keyword)
                        || containtsIgnoreCase(t.information(), keyword))
                .filter(t -> category == null || category.isBlank()
                        || (t.category() != null && t.category().equalsIgnoreCase(category.strip())))
                .filter(t -> priority == null || t.priority() == priority)
                .filter(t -> status == null || t.status() == status)
                .sorted(comparator)
                .toList();
    }

    private boolean containtsIgnoreCase(String value, String lowerKeyword) {
        return value != null && value.toLowerCase().contains(lowerKeyword);
    }

    private Comparator<Ticket> resolveComparator(String sortBy, String sortDir) {
        Comparator<Ticket> comparator = switch (sortBy) {
            case "id" -> Comparator.comparing(Ticket::id);
            case "ticketNumber" -> Comparator.comparing(Ticket::ticketNumber, String.CASE_INSENSITIVE_ORDER);
            case "title" -> Comparator.comparing(Ticket::title, String.CASE_INSENSITIVE_ORDER);
            case "category" -> Comparator.comparing(Ticket::category, String.CASE_INSENSITIVE_ORDER);
            case "priority" -> Comparator.comparing(Ticket::priority);
            case "status" -> Comparator.comparing(Ticket::status);
            case "createdAt" -> Comparator.comparing(Ticket::createdAt);
            default -> throw new InvalidTicketRequestException("Invalid sortBy field: " + sortBy);

        };

        return switch (sortDir.toLowerCase()) {
            case "asc" -> comparator;
            case "desc" -> comparator.reversed();
            default -> throw new InvalidTicketRequestException("invalid sortDir: must asc or desc");
        };
    }

    public void validateId(long id) {
        if (id <= 0) {
            throw new InvalidTicketRequestException("Ticket ID cannot less than zero");
        }
    }

    public String normalizedString(String name) {
        return name == null ? null : name.strip();
    }
}
