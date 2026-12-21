package com.koda.kodadesk.ticket.services;

import java.time.Instant;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodadesk.auth.enums.RoleCode;
import com.koda.kodadesk.auth.models.User;
import com.koda.kodadesk.common.aspect.TrackExecutionTime;
import com.koda.kodadesk.supportteammember.enums.TeamMemberRole;
import com.koda.kodadesk.supportteammember.repositories.SupportTeamMemberRepository;
import com.koda.kodadesk.ticket.config.TicketProperties;
import com.koda.kodadesk.ticket.dtos.PageResponse;
import com.koda.kodadesk.ticket.dtos.TicketStatusSummaryResponse;
import com.koda.kodadesk.ticket.dtos.TicketSummary;
import com.koda.kodadesk.ticket.dtos.TicketSummaryResponse;
import com.koda.kodadesk.ticket.enums.TicketPriority;
import com.koda.kodadesk.ticket.enums.TicketStatus;
import com.koda.kodadesk.ticket.enums.TicketType;
import com.koda.kodadesk.ticket.exceptions.AccessDeniedException;
import com.koda.kodadesk.ticket.exceptions.InvalidTicketRequestException;
import com.koda.kodadesk.ticket.exceptions.ResourceNotFoundException;
import com.koda.kodadesk.ticket.models.Ticket;
import com.koda.kodadesk.ticket.repositories.TicketRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class TicketQueryService {

    private final TicketRepository repository;
    private final SupportTeamMemberRepository memberRepository;
    private final TicketProperties properties;

    private static final Set<String> SORTABLE_FIELDS = Set.of(
            "id",
            "ticketNumber",
            "title",
            "priority",
            "status",
            "createdAt",
            "updatedAt");

    private Pageable createPageable(
            int page,
            int size,
            String sortBy,
            String sortDir) {
        if (page < 1) {
            throw new InvalidTicketRequestException("Page must be greater than or equal to 1");
        }

        if (size < 1 || size > properties.maxPageSize()) {
            throw new InvalidTicketRequestException(
                    "Page size must be between 1 and " + properties.maxPageSize());
        }

        String field = (sortBy == null || sortBy.isBlank()) ? "createdAt" : sortBy.strip();
        if (!SORTABLE_FIELDS.contains(field)) {
            throw new InvalidTicketRequestException("Unsupported sorting field: " + field);
        }

        Sort.Direction direction = resolveDirection(sortDir);
        Sort sort = Sort.by(direction, field);

        if (!"id".equals(field)) {
            sort = sort.and(Sort.by("id"));
        }

        return PageRequest.of(page - 1, size, sort);
    }

    private Sort.Direction resolveDirection(String sortDir) {
        if (sortDir == null || sortDir.isBlank()) {
            return Sort.Direction.DESC;
        }
        return switch (sortDir.strip().toLowerCase()) {
            case "asc" -> Sort.Direction.ASC;
            case "desc" -> Sort.Direction.DESC;
            default -> throw new InvalidTicketRequestException("Invalid sortDir: must be asc or desc");
        };
    }

    @TrackExecutionTime
    public Ticket findById(long id, User currentUser) {
        if (id <= 0) {
            throw new InvalidTicketRequestException("Ticket ID must be positive");
        }

        Ticket ticket = repository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with ID: " + id));

        validateTicketReadAccess(ticket, currentUser);
        return ticket;
    }

    @TrackExecutionTime
    public PageResponse<TicketSummaryResponse> search(
            String keyword,
            Long categoryId,
            TicketType ticketType,
            TicketPriority priority,
            TicketStatus status,
            Long supportTeamId,
            Long assigneeId,
            Instant createdFrom,
            Instant createdTo,
            String sortBy,
            String sortDir,
            int page,
            int size,
            User currentUser) {
        String normalizedKeyword = keyword == null ? "" : keyword.strip();
        if (normalizedKeyword.length() > 120) {
            throw new InvalidTicketRequestException("Search keyword must not exceed 120 characters");
        }

        Pageable pageable = createPageable(page, size, sortBy, sortDir);

        Long scopedRequesterId = null;
        Long scopedAssigneeId = null;
        boolean applyTeamScope = false;
        List<Long> scopedTeamIds = List.of(-1L);

        if (!currentUser.hasRole(RoleCode.ADMIN)) {
            if (currentUser.hasRole(RoleCode.SUPERVISOR)) {
                applyTeamScope = true;
                List<Long> teamIds = memberRepository.findManagedTeamIdsBySupervisorId(currentUser.getId());
                if (!teamIds.isEmpty()) {
                    scopedTeamIds = teamIds;
                }
            } else if (currentUser.hasRole(RoleCode.AGENT)) {
                scopedAssigneeId = currentUser.getId();
            } else {
                scopedRequesterId = currentUser.getId();
            }
        }

        log.debug("Searching tickets: keyword='{}', categoryId={}, status={}, page={}, size={}, sort={}",
                normalizedKeyword, categoryId, status, page, size, pageable.getSort());

        Page<Ticket> result = repository.searchTickets(
                normalizedKeyword,
                categoryId,
                ticketType,
                priority,
                status,
                supportTeamId,
                assigneeId,
                createdFrom,
                createdTo,
                scopedRequesterId,
                scopedAssigneeId,
                applyTeamScope,
                scopedTeamIds,
                pageable);

        return PageResponse.from(result.map(TicketSummaryResponse::from));
    }

    @TrackExecutionTime
    public PageResponse<TicketSummaryResponse> findCatalogProjection(int page, int size) {
        Pageable pageable = createPageable(page, size, "id", "desc");
        return PageResponse.from(repository.findCatalogProjection(pageable));
    }

    private void validateTicketReadAccess(Ticket ticket, User user) {
        if (user.hasRole(RoleCode.ADMIN))
            return;
        if (ticket.isOwnedBy(user.getId()))
            return;
        if (ticket.isAssignedTo(user.getId()))
            return;

        boolean isSupervisorOfTeam = memberRepository.existsBySupportTeamIdAndUserIdAndMemberRoleAndIsActiveTrue(
                ticket.getSupportTeam().getId(), user.getId(), TeamMemberRole.SUPERVISOR);
        if (!isSupervisorOfTeam) {
            throw new AccessDeniedException("You do not have permission to access this ticket");
        }
    }

    @Transactional(readOnly = true)
    public TicketSummary getSummary(User currentUser) {
        boolean isAdmin = currentUser.hasRole(RoleCode.ADMIN);
        Long scopeRequesterId = currentUser.hasRole(RoleCode.REQUESTER) ? currentUser.getId() : null;
        Long scopeAssigneeId = currentUser.hasRole(RoleCode.AGENT) ? currentUser.getId() : null;

        List<Long> supervisorTeamIds = List.of();
        boolean hasTeamScope = false;

        if (!isAdmin && currentUser.hasRole(RoleCode.SUPERVISOR)) {
            supervisorTeamIds = memberRepository
                    .findActiveTeamIdsByUserIdAndRole(currentUser.getId(), TeamMemberRole.SUPERVISOR);
            hasTeamScope = !supervisorTeamIds.isEmpty();
        }

        Collection<Long> safeTeamIds = hasTeamScope ? supervisorTeamIds : List.of(-1L);

        List<TicketStatusSummaryResponse> rawCounts = repository.summarizeByStatus(
                isAdmin,
                scopeRequesterId,
                scopeAssigneeId,
                hasTeamScope,
                safeTeamIds);

        Map<TicketStatus, Long> countsMap = new EnumMap<>(TicketStatus.class);
        for (TicketStatus status : TicketStatus.values()) {
            countsMap.put(status, 0L);
        }

        long total = 0L;
        for (TicketStatusSummaryResponse row : rawCounts) {
            countsMap.put(row.status(), row.count());
            total += row.count();
        }

        List<TicketStatusSummaryResponse> byStatus = countsMap.entrySet()
                .stream()
                .map(entry -> new TicketStatusSummaryResponse(entry.getKey(), entry.getValue()))
                .toList();

        return new TicketSummary(total, byStatus);
    }
}
