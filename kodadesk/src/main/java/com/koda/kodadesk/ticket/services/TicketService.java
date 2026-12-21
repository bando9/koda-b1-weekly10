package com.koda.kodadesk.ticket.services;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodadesk.auth.enums.RoleCode;
import com.koda.kodadesk.auth.models.User;
import com.koda.kodadesk.category.exceptions.CategoryNotFoundException;
import com.koda.kodadesk.category.models.Category;
import com.koda.kodadesk.category.repositories.CategoryRepository;
import com.koda.kodadesk.common.aspect.TrackExecutionTime;
import com.koda.kodadesk.supportteammember.enums.TeamMemberRole;
import com.koda.kodadesk.supportteammember.models.SupportTeamMember;
import com.koda.kodadesk.supportteammember.repositories.SupportTeamMemberRepository;
import com.koda.kodadesk.ticket.dtos.CreateTicketRequest;
import com.koda.kodadesk.ticket.enums.TicketStatus;
import com.koda.kodadesk.ticket.exceptions.AccessDeniedException;
import com.koda.kodadesk.ticket.exceptions.InvalidTicketRequestException;
import com.koda.kodadesk.ticket.exceptions.ResourceNotFoundException;
import com.koda.kodadesk.ticket.histories.models.TicketHistory;
import com.koda.kodadesk.ticket.histories.repositories.TicketHistoryRepository;
import com.koda.kodadesk.ticket.models.Ticket;
import com.koda.kodadesk.ticket.repositories.TicketRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketService {
    private final TicketRepository ticketRepository;
    private final CategoryRepository categoryRepository;
    private final SupportTeamMemberRepository supportTeamMemberRepository;
    private final TicketHistoryRepository ticketHistoryRepository;

    // private final TicketProperties properties;
    // private final int MAX_PAGE_SIZE = 100;

    public Optional<Ticket> findByIdViaSelfInvocation(long id) {
        return this.findById(id);
    }

    @TrackExecutionTime
    @Transactional(readOnly = true)
    public Optional<Ticket> findById(long id) {
        validateId(id);

        return ticketRepository.findWithDetailsById(id);
    }

    @TrackExecutionTime
    @Transactional
    public Ticket create(CreateTicketRequest request, User requester) {

        if (!requester.getIsActive()) {
            throw new InvalidTicketRequestException("Inactive user cannot create a ticket");
        }

        Category category = categoryRepository.findWithSupportTeamById(request.categoryId()).orElseThrow(
                () -> new CategoryNotFoundException("category not found with ID: " + request.categoryId()));

        if (!category.isActive() || !category.getSupportTeam().isActive()) {
            throw new InvalidTicketRequestException("Cannot create ticket with inactive category or support team");
        }

        String ticketNumber = generateUniqueTicketNumber();

        Ticket ticket = new Ticket(
                ticketNumber,
                requester,
                category,
                normalizedString(request.title()),
                normalizedString(request.description()),
                request.ticketType(),
                request.priority());

        Ticket saved = ticketRepository.saveAndFlush(ticket);

        recordHistory(
                saved,
                requester,
                "CREATED",
                null,
                Map.of(
                        "status", saved.getStatus().name(),
                        "supportTeam", saved.getSupportTeam().getCode(),
                        "category", category.getCode()),
                "Ticket created and automatically routed to " + saved.getSupportTeam().getName());

        return saved;
    }

    @TrackExecutionTime
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.READ_COMMITTED)

    public Ticket assign(long id, long agentUserId, Long expectedVersion, User supervisor) {
        Ticket ticket = getManagedTicketForUpdate(id, expectedVersion);

        boolean isTeamSupervisor = supervisor.hasRole(RoleCode.ADMIN)
                || supportTeamMemberRepository.existsBySupportTeamIdAndUserIdAndMemberRoleAndIsActiveTrue(
                        ticket.getSupportTeam().getId(),
                        supervisor.getId(),
                        TeamMemberRole.SUPERVISOR);

        if (!isTeamSupervisor) {
            throw new AccessDeniedException(
                    "Supervisor does not belong to support team: " + ticket.getSupportTeam().getCode());
        }

        SupportTeamMember agentMember = supportTeamMemberRepository
                .findBySupportTeamIdAndUserIdAndIsActiveTrue(ticket.getSupportTeam().getId(), agentUserId)
                .orElseThrow(
                        () -> new InvalidTicketRequestException("Selected agent is not a member of this support team"));

        if (!agentMember.isAssignable()) {
            throw new InvalidTicketRequestException("agent account or support team is inavtive");
        }

        String oldAssignee = ticket.getAssignee() != null ? ticket.getAssignee().getUsername() : null;

        User agent = agentMember.getUser();

        ticket.assignTo(agent);

        recordHistory(
                ticket,
                supervisor, oldAssignee, null, null, oldAssignee);

        return ticket;

    }

    @Transactional
    @TrackExecutionTime
    public Ticket startWorking(long id, Long expectedVersion, User agent) {
        Ticket ticket = getManagedTicketForUpdate(id, expectedVersion);
        validateAssignedAgent(ticket, agent);

        TicketStatus oldStatus = ticket.getStatus();

        ticket.startWorking();

        recordHistory(
                ticket,
                agent,
                "STARTED",
                Map.of("status", oldStatus.name()),
                Map.of("status", ticket.getStatus().name()),
                "Agent started working on ticket");

        return ticket;
    }

    @TrackExecutionTime
    @Transactional
    public Ticket hold(long id, String pendingReason, Long expectedVersion, User agent) {
        Ticket ticket = getManagedTicketForUpdate(id, expectedVersion);
        validateAssignedAgent(ticket, agent);

        String normalizedReason = normalizedString(pendingReason);
        if (normalizedReason == null || normalizedReason.isBlank()) {
            throw new InvalidTicketRequestException("pending reason is required");
        }

        TicketStatus oldStatus = ticket.getStatus();
        ticket.hold(normalizedReason);

        recordHistory(
                ticket,
                agent,
                "PENDING",
                Map.of("status", oldStatus.name()),
                Map.of("status", ticket.getStatus().name(), "pendingReason", normalizedReason),
                "Ticket put on hold");

        return ticket;
    }

    @TrackExecutionTime
    @Transactional
    public Ticket continueWorking(long id, Long expectedVersion, User agent) {
        Ticket ticket = getManagedTicketForUpdate(id, expectedVersion);
        validateAssignedAgent(ticket, agent);

        TicketStatus oldStatus = ticket.getStatus();
        ticket.continueWorking();

        recordHistory(
                ticket,
                agent,
                "CONTINUED",
                Map.of("status", oldStatus.name()),
                Map.of("status", ticket.getStatus().name()),
                "Agent continued working on ticket");

        return ticket;
    }

    @TrackExecutionTime
    @Transactional
    public Ticket resolve(long id, String resolutionSummary, Long expectedVersion, User agent) {
        Ticket ticket = getManagedTicketForUpdate(id, expectedVersion);

        String normalizedSummary = normalizedString(resolutionSummary);
        if (normalizedSummary == null || normalizedSummary.isBlank()) {
            throw new InvalidTicketRequestException("Resolution summary is required");
        }

        TicketStatus oldStatus = ticket.getStatus();
        ticket.resolve(normalizedSummary);

        recordHistory(
                ticket,
                agent,
                "RESOLVED",
                Map.of("status", oldStatus.name()),
                Map.of("status", ticket.getStatus().name(), "resolutionSummary", normalizedSummary),
                "Ticket resolved by agent");

        return ticket;
    }

    @Transactional
    @TrackExecutionTime
    public Ticket reopen(long id, Long expectedVersion, User requester) {
        Ticket ticket = getManagedTicketForUpdate(id, expectedVersion);
        validateAssignedAgent(ticket, requester);

        TicketStatus oldStatus = ticket.getStatus();
        ticket.reopen();

        recordHistory(
                ticket,
                requester,
                "REOPENED",
                Map.of("status", oldStatus.name()),
                Map.of("status", ticket.getStatus().name()),
                "Ticket reopened by requester");

        return ticket;
    }

    @Transactional
    @TrackExecutionTime
    public Ticket confirmResolution(long id, Long expectedVersion, User requester) {
        Ticket ticket = getManagedTicketForUpdate(id, expectedVersion);
        validateAssignedAgent(ticket, requester);

        TicketStatus oldStatus = ticket.getStatus();
        ticket.confirmResolution();

        recordHistory(
                ticket,
                requester,
                "CLOSED",
                Map.of("status", oldStatus.name()),
                Map.of("status", ticket.getStatus().name()),
                "Resolution confirmed and ticket closed by requester");

        return ticket;
    }

    // *HELPER

    public void validateId(long id) {
        if (id <= 0) {
            throw new InvalidTicketRequestException("Ticket ID cannot less than zero");
        }
    }

    public void validateAssignedAgent(Ticket ticket, User agent) {

    }

    public String normalizedString(String name) {
        return name == null ? null : name.strip();
    }

    private String generateUniqueTicketNumber() {
        String datePart = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String randomPart = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "TKT-" + datePart + "-" + randomPart;
    }

    private void recordHistory(
            Ticket ticket,
            User actor,
            String action,
            Map<String, Object> oldValues,
            Map<String, Object> newValues,
            String description) {
        TicketHistory history = new TicketHistory(ticket, actor, action, oldValues, newValues, description);
        ticketHistoryRepository.save(history);
    }

    private Ticket getManagedTicketForUpdate(long id, Long expectedVersion) {
        validateId(id);

        Ticket ticket = ticketRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with ID: " + id));

        if (expectedVersion == null) {
            throw new InvalidTicketRequestException("Ticket version is required for concurrency control");
        }
        if (!Objects.equals(ticket.getVersion(), expectedVersion)) {
            throw new ObjectOptimisticLockingFailureException(Ticket.class, id);
        }

        return ticket;
    }
}
