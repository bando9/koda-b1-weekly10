package com.koda.kodadesk.ticket.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.koda.kodadesk.category.models.Category;
import com.koda.kodadesk.category.repositories.CategoryRepository;
import com.koda.kodadesk.ticket.config.TicketProperties;
import com.koda.kodadesk.ticket.dtos.CreateTicketRequest;
import com.koda.kodadesk.ticket.dtos.UpdateTicketRequest;
import com.koda.kodadesk.ticket.enums.TicketPriority;
import com.koda.kodadesk.ticket.enums.TicketStatus;
import com.koda.kodadesk.ticket.exceptions.ResourceNotFoundException;
import com.koda.kodadesk.ticket.exceptions.TicketRuleViolationException;
import com.koda.kodadesk.ticket.models.Ticket;
import com.koda.kodadesk.ticket.repositories.TicketRepository;

@ExtendWith(MockitoExtension.class)
public class TicketServiceTest {

    @Mock
    private TicketRepository repository;

    @Mock
    private CategoryRepository categoryRepository;

    private TicketService service;

    @BeforeEach
    void setup() {
        TicketProperties properties = new TicketProperties(50);
        service = new TicketService(repository, properties);
    }

    @Test
    void shouldCreateTicketWhenRequestIsValid() {
        // Arrange
        CreateTicketRequest request = new CreateTicketRequest(
                "VPN Connection Failed",
                "Cannot connect to corporate VPN",
                "bando@company.com",
                "Network",
                TicketPriority.HIGH);

        Ticket mockSavedTicket = new Ticket(
                1L,
                "KD-202612-0001",
                "VPN Connection Failed",
                "Cannot connect to corporate VPN",
                "bando@company.com",
                "Network",
                TicketPriority.HIGH,
                TicketStatus.OPEN,
                LocalDateTime.now());

        when(repository.create(
                eq("VPN Connection Failed"),
                eq("Cannot connect to corporate VPN"),
                eq(TicketPriority.HIGH),
                eq(TicketStatus.OPEN),
                any(LocalDateTime.class)))
                .thenReturn(mockSavedTicket);

        // Act
        Ticket result = service.create(request);

        // Assert
        assertEquals(1L, result.id());
        assertEquals("VPN Connection Failed", result.title());
        assertEquals(TicketStatus.OPEN, result.status());
        assertEquals(TicketPriority.HIGH, result.priority());
        assertNotNull(result.ticketNumber());

        verify(repository).create(
                eq("VPN Connection Failed"),
                eq("Cannot connect to corporate VPN"),
                eq(TicketPriority.HIGH),
                eq(TicketStatus.OPEN),
                any(LocalDateTime.class));
    }

    @Test
    void shouldThrowExceptionWhenCategoryDoesNotExistOnCreate() {
        // Arrange
        CreateTicketRequest request = new CreateTicketRequest(
                "Laptop Broken",
                "Screen flickering",
                "user@company.com",
                "UnknownCategory",
                TicketPriority.LOW);

        Category networkCategory = new Category(1L, "Network", "Network issues", LocalDateTime.now());
        when(categoryRepository.findAll()).thenReturn(List.of(networkCategory));

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> service.create(request));
        verify(repository, never()).create(any(), any(), any(), any(), any());
    }

    @Test
    void shouldReturnTicketWhenIdExists() {
        // Arrange
        Ticket ticket = new Ticket(
                1L, "KD-202612-0001", "Printer Jammed", "Tray 2 stuck",
                "andi@company.com", "Hardware", TicketPriority.MEDIUM, TicketStatus.OPEN, LocalDateTime.now());

        when(repository.findById(1L)).thenReturn(Optional.of(ticket));

        // Act
        Optional<Ticket> result = service.findById(1L);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(ticket, result.orElseThrow());
        verify(repository).findById(1L);
    }

    @Test
    void shouldReturnEmptyWhenTicketDoesNotExist() {
        // Arrange
        when(repository.findById(999L)).thenReturn(Optional.empty());

        // Act
        Optional<Ticket> result = service.findById(999L);

        // Assert
        assertTrue(result.isEmpty());
        verify(repository).findById(999L);
    }

    @ParameterizedTest
    @ValueSource(longs = { 0L, -1L, -100L })
    void shouldThrowExceptionWhenIdIsInvalid(long invalidId) {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> service.findById(invalidId));
        verify(repository, never()).findById(invalidId);
    }

    @Test
    void shouldThrowExceptionWhenReopeningClosedTicket() {
        // Arrange
        Ticket closedTicket = new Ticket(
                1L, "KD-202612-0001", "Old Issue", "Desc",
                "user@mail.com", "Hardware", TicketPriority.MEDIUM, TicketStatus.CLOSED, LocalDateTime.now());
        UpdateTicketRequest request = new UpdateTicketRequest(
                "Old Issue", "Desc", "user@mail.com", "Hardware", TicketPriority.MEDIUM, TicketStatus.OPEN);

        when(repository.findById(1L)).thenReturn(Optional.of(closedTicket));

        // Act & Assert
        assertThrows(TicketRuleViolationException.class, () -> service.update(1L, request));
        verify(repository, never()).update(any(Ticket.class));
    }

    @Test
    void shouldFilterTicketsByCategoryPriorityAndStatus() {
        // Arrange
        Ticket t1 = new Ticket(1L, "KD-01", "VPN Down", "Desc", "a@mail.com",
                "Network", TicketPriority.CRITICAL, TicketStatus.OPEN, LocalDateTime.now());
        Ticket t2 = new Ticket(2L, "KD-02", "Mouse Rusak", "Desc", "b@mail.com",
                "Hardware", TicketPriority.LOW, TicketStatus.OPEN, LocalDateTime.now());

        when(repository.findAll()).thenReturn(List.of(t1, t2));

        // Act
        List<Ticket> result = service.findFiltered(
                null, "Network", TicketPriority.CRITICAL, TicketStatus.OPEN, "createdAt", "desc");

        // Assert
        assertEquals(1, result.size());
        assertEquals("KD-01", result.getFirst().ticketNumber());
        verify(repository).findAll();
    }
}