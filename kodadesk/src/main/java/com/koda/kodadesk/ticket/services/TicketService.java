package com.koda.kodadesk.ticket.services;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodadesk.auth.enums.RoleCode;
import com.koda.kodadesk.auth.models.User;
import com.koda.kodadesk.auth.security.CurrentUserProvider;
import com.koda.kodadesk.category.exceptions.CategoryNotFoundException;
import com.koda.kodadesk.category.models.Category;
import com.koda.kodadesk.category.repositories.CategoryRepository;
import com.koda.kodadesk.common.aspect.TrackExecutionTime;
import com.koda.kodadesk.supportteammember.enums.TeamMemberRole;
import com.koda.kodadesk.supportteammember.models.SupportTeamMember;
import com.koda.kodadesk.supportteammember.repositories.SupportTeamMemberRepository;
import com.koda.kodadesk.ticket.dtos.CreateTicketRequest;
import com.koda.kodadesk.ticket.dtos.TicketFilterRequest;
import com.koda.kodadesk.ticket.enums.TicketStatus;
import com.koda.kodadesk.ticket.exceptions.AccessDeniedException;
import com.koda.kodadesk.ticket.exceptions.InvalidTicketRequestException;
import com.koda.kodadesk.ticket.exceptions.ResourceNotFoundException;
import com.koda.kodadesk.ticket.histories.models.TicketHistory;
import com.koda.kodadesk.ticket.histories.repositories.TicketHistoryRepository;
import com.koda.kodadesk.ticket.models.Ticket;
import com.koda.kodadesk.ticket.repositories.TicketRepository;

import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketService {
    private final TicketRepository ticketRepository;
    private final CategoryRepository categoryRepository;
    private final SupportTeamMemberRepository supportTeamMemberRepository;
    private final TicketHistoryRepository ticketHistoryRepository;
    private final CurrentUserProvider currentUserProvider;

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
    @PreAuthorize("hasRole('REQUESTER')")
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

    @Transactional(readOnly = true)
    public List<Ticket> findAllEntitiesForExport(TicketFilterRequest filter) {
        User currentUser = currentUserProvider.getCurrentUser();
        Specification<Ticket> spec = buildScopedSpecification(currentUser, filter);
        return ticketRepository.findAll(spec, Sort.by(Sort.Direction.DESC, Ticket::getCreatedAt));
    }

    @TrackExecutionTime
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasAnyRole('SUPERVISOR', 'ADMIN')")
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
            throw new InvalidTicketRequestException("agent account or support team is inactive");
        }

        User agent = agentMember.getUser();
        if (!agent.hasRole(RoleCode.AGENT)) {
            throw new InvalidTicketRequestException("Ticket can only assigned to a user with role AGENT only");
        }

        if (ticket.getAssignee() != null && ticket.getId().equals(agent.getId())) {
            throw new InvalidTicketRequestException("Ticket is already assigned to" + agent.getFullName());
        }

        String oldAssignee = ticket.getAssignee() != null ? ticket.getAssignee().getUsername() : null;
        Map<String, Object> oldValues = oldAssignee != null ? Map.of("assignee", oldAssignee) : null;

        ticket.assignTo(agent);

        recordHistory(
                ticket,
                supervisor,
                "ASSIGNED",
                oldValues,
                Map.of("assignee", agent.getUsername()),
                "Ticket assigned to " + agent.getFullName());

        return ticket;
    }

    @Transactional
    @TrackExecutionTime
    @PreAuthorize("hasRole('AGENT')")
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
    @PreAuthorize("hasRole('AGENT')")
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
                "HELD",
                Map.of("status", oldStatus.name()),
                Map.of("status", ticket.getStatus().name(), "pendingReason", normalizedReason),
                "Ticket put on hold " + normalizedReason);

        return ticket;
    }

    @TrackExecutionTime
    @Transactional
    @PreAuthorize("hasRole('AGENT')")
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
    @PreAuthorize("hasRole('AGENT')")
    public Ticket resolve(long id, String resolutionSummary, Long expectedVersion, User agent) {
        Ticket ticket = getManagedTicketForUpdate(id, expectedVersion);
        validateAssignedAgent(ticket, agent);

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
    @PreAuthorize("hasRole('REQUESTER')")
    public Ticket reopen(long id, Long expectedVersion, User requester) {
        Ticket ticket = getManagedTicketForUpdate(id, expectedVersion);
        if (!ticket.isOwnedBy(requester.getId())) {
            throw new AccessDeniedException("yout dont have permission to access this ticket");
        }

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
    @PreAuthorize("hasRole('REQUESTER')")
    public Ticket confirmResolution(long id, Long expectedVersion, User requester) {
        Ticket ticket = getManagedTicketForUpdate(id, expectedVersion);

        if (!ticket.isOwnedBy(requester.getId())) {
            throw new AccessDeniedException("Only the ticket requester can confirm resolution");
        }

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

    @Transactional
    @TrackExecutionTime
    @PreAuthorize("hasAnyRole('REQUESTER', 'SUPERVISOR', 'ADMIN')")
    public Ticket cancel(long id, String reason, Long expectedVersion, User actor) {
        Ticket ticket = getManagedTicketForUpdate(id, expectedVersion);

        boolean isAdmin = actor.hasRole(RoleCode.ADMIN);
        boolean isTeamSupervisor = actor.hasRole(RoleCode.SUPERVISOR)
                && supportTeamMemberRepository.existsBySupportTeamIdAndUserIdAndMemberRoleAndIsActiveTrue(
                        ticket.getSupportTeam().getId(),
                        actor.getId(),
                        TeamMemberRole.SUPERVISOR);
        boolean isOwner = ticket.isOwnedBy(actor.getId());

        if (!isAdmin && !isTeamSupervisor) {
            if (!isOwner) {

                throw new AccessDeniedException("you dont have permission to cancel ticket");
            }

            if (ticket.getStatus() != TicketStatus.OPEN) {
                throw new InvalidTicketRequestException("Requester can only cancel the ticket in OPEN status");
            }
        }

        String normalizedReason = normalizedString(reason);
        if (normalizedReason == null || normalizedReason.isBlank()) {
            throw new InvalidTicketRequestException("Cancellation reason is required");
        }

        TicketStatus oldStatus = ticket.getStatus();
        ticket.cancel(normalizedReason);

        recordHistory(
                ticket,
                actor,
                "CANCELLED",
                Map.of("status", oldStatus.name()),
                Map.of("status", ticket.getStatus().name(), "cancellationReason", normalizedReason),
                "Ticket cancelled: " + normalizedReason);

        return ticket;
    }

    // *HELPER

    public void validateId(long id) {
        if (id <= 0) {
            throw new InvalidTicketRequestException("Ticket ID cannot less than zero");
        }
    }

    public void validateAssignedAgent(Ticket ticket, User agent) {
        if (!ticket.isAssignedTo(agent.getId())) {
            throw new AccessDeniedException("Only the assigned agent can perform this action");
        }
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

    private Specification<Ticket> buildScopedSpecification(User currentUser, TicketFilterRequest filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 1. Scope berdasarkan RBAC
            if (currentUser.hasRole(RoleCode.ADMIN)) {
                // ADMIN bisa export semua tiket (tidak perlu filter tambahan)
            } else if (currentUser.hasRole(RoleCode.SUPERVISOR) || currentUser.hasRole(RoleCode.AGENT)) {
                // Hanya tiket di support team tempat user aktif sebagai member,
                // atau tiket yang di-assign langsung ke dirinya
                Subquery<Long> teamSubquery = query.subquery(Long.class);
                Root<SupportTeamMember> memberRoot = teamSubquery.from(SupportTeamMember.class);
                teamSubquery.select(memberRoot.get("supportTeam").get("id"))
                        .where(
                                cb.equal(memberRoot.get("user").get("id"), currentUser.getId()),
                                cb.isTrue(memberRoot.get("isActive")));

                Predicate inTeam = root.get("supportTeam").get("id").in(teamSubquery);
                Predicate assignedToMe = cb.equal(root.get("assignee").get("id"), currentUser.getId());
                predicates.add(cb.or(inTeam, assignedToMe));
            } else {
                // REQUESTER hanya boleh export tiket miliknya sendiri
                predicates.add(cb.equal(root.get("requester").get("id"), currentUser.getId()));
            }

            // 2. Filter dinamis dari TicketFilterRequest (sesuaikan nama field DTO-mu)
            if (filter != null) {
                if (filter.status() != null) {
                    predicates.add(cb.equal(root.get("status"), filter.status()));
                }
                if (filter.priority() != null) {
                    predicates.add(cb.equal(root.get("priority"), filter.priority()));
                }
                if (filter.categoryId() != null) {
                    predicates.add(cb.equal(root.get("category").get("id"), filter.categoryId()));
                }
                if (filter.keyword() != null && !filter.keyword().isBlank()) {
                    String pattern = "%" + filter.keyword().trim().toLowerCase() + "%";
                    Predicate matchTitle = cb.like(cb.lower(root.get("title")), pattern);
                    Predicate matchNumber = cb.like(cb.lower(root.get("ticketNumber")), pattern);
                    predicates.add(cb.or(matchTitle, matchNumber));
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

}
