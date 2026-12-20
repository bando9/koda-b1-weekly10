package com.koda.kodadesk.ticket.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.koda.kodadesk.common.filter.SecurityHeadersFilter;
import com.koda.kodadesk.common.interceptor.HandlerLoggingInterceptor;
import com.koda.kodadesk.config.CorsProperties;
import com.koda.kodadesk.config.WebMvcConfiguration;
import com.koda.kodadesk.exception.GlobalExceptionHandler;
import com.koda.kodadesk.ticket.controllers.TicketController;
import com.koda.kodadesk.ticket.dtos.CreateTicketRequest;
import com.koda.kodadesk.ticket.dtos.UpdateTicketRequest;
import com.koda.kodadesk.ticket.enums.TicketPriority;
import com.koda.kodadesk.ticket.enums.TicketStatus;
import com.koda.kodadesk.ticket.models.Ticket;
import com.koda.kodadesk.ticket.models.TicketPage;
import com.koda.kodadesk.ticket.services.TicketService;

import tools.jackson.databind.ObjectMapper;

@WebMvcTest(TicketController.class)
@Import({
        GlobalExceptionHandler.class,
        SecurityHeadersFilter.class,
        WebMvcConfiguration.class,
        HandlerLoggingInterceptor.class,
        CorsProperties.class
})
@TestPropertySource(properties = {
        "kodadesk.cors.allowed-origins=http://localhost:5173"
})
public class TicketControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TicketService service;

    @Test
    void shouldReturn201AndSecurityHeadersWhenCreateTicketRequestIsValid() throws Exception {
        // Arrange
        CreateTicketRequest request = new CreateTicketRequest(
                "Printer Jammed",
                "Paper stuck in tray 2",
                "andi@company.com",
                "Hardware",
                TicketPriority.MEDIUM);
        Ticket created = new Ticket(
                10L, "KD-202612-0010", "Printer Jammed", "Paper stuck in tray 2",
                "andi@company.com", "Hardware", TicketPriority.MEDIUM, TicketStatus.OPEN, LocalDateTime.now());
        when(service.create(any(CreateTicketRequest.class))).thenReturn(created);

        // Act & Assert
        mockMvc.perform(post("/api/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/tickets/10"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(jsonPath("$.ticketNumber").value("KD-202612-0010"))
                .andExpect(jsonPath("$.status").value("OPEN"));
    }

    @Test
    void shouldReturn400WhenCreateTicketInputIsInvalid() throws Exception {
        // Arrange (gagal @Valid Bean Validation)
        CreateTicketRequest invalidRequest = new CreateTicketRequest(
                "ab", "", "", "", null);

        // Act & Assert
        mockMvc.perform(post("/api/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    // --- FIND BY ID ---

    @Test
    void shouldReturn200WhenTicketIdExists() throws Exception {
        // Arrange
        Ticket ticket = new Ticket(
                1L, "KD-202612-0001", "VPN Down", "Cannot connect",
                "bando@company.com", "Network", TicketPriority.HIGH, TicketStatus.OPEN, LocalDateTime.now());
        when(service.findById(1L)).thenReturn(Optional.of(ticket));

        // Act & Assert
        mockMvc.perform(get("/api/tickets/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("VPN Down"));
    }

    @Test
    void shouldReturn404WhenTicketIdDoesNotExist() throws Exception {
        // Arrange (Controller memakai ResponseEntity.of(Optional.empty()) -> 404 tanpa
        // body)
        when(service.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/api/tickets/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn400WhenTicketIdIsNotPositive() throws Exception {
        // Act & Assert (Controller: if (id <= 0) return
        mockMvc.perform(get("/api/tickets/0"))
                .andExpect(status().isBadRequest());
    }

    // --- FIND ALL, FILTERING & CORS ---

    @Test
    void shouldReturnPagedTicketsWhenQueryParametersAreValid() throws Exception {
        // Arrange
        Ticket ticket = new Ticket(
                1L, "KD-202612-0001", "VPN Down", "Cannot connect",
                "bando@company.com", "Network", TicketPriority.CRITICAL, TicketStatus.OPEN, LocalDateTime.now());
        TicketPage pageResult = new TicketPage(List.of(ticket), 1, 10, 1L, 1);

        when(service.findPage(
                eq("vpn"), eq("Network"), eq(TicketPriority.CRITICAL), eq(TicketStatus.OPEN),
                eq("createdAt"), eq("desc"), eq(1), eq(10))).thenReturn(pageResult);

        // Act & Assert
        mockMvc.perform(get("/api/tickets")
                .param("search", "vpn")
                .param("filter", "Network")
                .param("priority", "CRITICAL")
                .param("status", "OPEN")
                .param("page", "1")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].ticketNumber").value("KD-202612-0001"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void shouldReturn403WhenCorsOriginIsNotAllowed() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/tickets")
                .header("Origin", "http://localhost:5555"))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturn404WhenUpdatingNonExistentTicket() throws Exception {
        // Arrange
        UpdateTicketRequest request = new UpdateTicketRequest(
                "Updated Title", "Updated Desc", "bando@company.com", "Network", TicketPriority.LOW,
                TicketStatus.IN_PROGRESS);
        when(service.update(eq(999L), any(UpdateTicketRequest.class))).thenReturn(Optional.empty());

        // Act & Assert (Controller melempar ResourceNotFoundException)
        mockMvc.perform(put("/api/tickets/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn204WhenTicketIsDeleted() throws Exception {
        // Arrange
        when(service.deleteById(1L)).thenReturn(true);

        // Act & Assert
        mockMvc.perform(delete("/api/tickets/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturn404WhenDeletingNonExistentTicket() throws Exception {
        // Arrange
        when(service.deleteById(999L)).thenReturn(false);

        // Act & Assert
        mockMvc.perform(delete("/api/tickets/999"))
                .andExpect(status().isNotFound());
    }
}