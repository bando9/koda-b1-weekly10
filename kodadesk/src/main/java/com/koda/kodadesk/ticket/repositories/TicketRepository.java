package com.koda.kodadesk.ticket.repositories;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.koda.kodadesk.ticket.dtos.TicketStatusSummaryResponse;
import com.koda.kodadesk.ticket.dtos.TicketSummaryResponse;
import com.koda.kodadesk.ticket.enums.TicketPriority;
import com.koda.kodadesk.ticket.enums.TicketStatus;
import com.koda.kodadesk.ticket.enums.TicketType;
import com.koda.kodadesk.ticket.models.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, Long>, JpaSpecificationExecutor<Ticket> {

    @Override
    @EntityGraph(attributePaths = { "requester", "category", "supportTeam", "assignee" })
    List<Ticket> findAll(Specification<Ticket> spec, Sort sort);

    @EntityGraph(attributePaths = { "requester", "category", "supportTeam", "assignee" })
    @Query("""
                SELECT t FROM Ticket t
                WHERE (:keyword = '' OR
                       LOWER(t.ticketNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                       LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                       LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%')))
                  AND (:categoryId IS NULL OR t.category.id = :categoryId)
                  AND (:ticketType IS NULL OR t.ticketType = :ticketType)
                  AND (:priority IS NULL OR t.priority = :priority)
                  AND (:status IS NULL OR t.status = :status)
                  AND (:supportTeamId IS NULL OR t.supportTeam.id = :supportTeamId)
                  AND (:assigneeId IS NULL OR t.assignee.id = :assigneeId)
                  AND (CAST(:createdFrom AS timestamp) IS NULL OR t.createdAt >= :createdFrom)
                  AND (CAST(:createdTo AS timestamp) IS NULL OR t.createdAt <= :createdTo)
                  AND (:scopedRequesterId IS NULL OR t.requester.id = :scopedRequesterId)
                  AND (:scopedAssigneeId IS NULL OR t.assignee.id = :scopedAssigneeId)
                  AND (:applyTeamScope = FALSE OR t.supportTeam.id IN :scopedTeamIds)
            """)
    Page<Ticket> searchTickets(
            @Param("keyword") String keyword,
            @Param("categoryId") Long categoryId,
            @Param("ticketType") TicketType ticketType,
            @Param("priority") TicketPriority priority,
            @Param("status") TicketStatus status,
            @Param("supportTeamId") Long supportTeamId,
            @Param("assigneeId") Long assigneeId,
            @Param("createdFrom") Instant createdFrom,
            @Param("createdTo") Instant createdTo,
            @Param("scopedRequesterId") Long scopedRequesterId,
            @Param("scopedAssigneeId") Long scopedAssigneeId,
            @Param("applyTeamScope") boolean applyTeamScope,
            @Param("scopedTeamIds") List<Long> scopedTeamIds,
            Pageable pageable);

    @EntityGraph(attributePaths = { "requester", "category", "supportTeam", "assignee" })
    Optional<Ticket> findWithDetailsById(Long id);

    // =================

    @EntityGraph(attributePaths = { "requester", "category", "supportTeam", "assignee" })
    Page<Ticket> findAllBy(Pageable pageable);

    @Query(value = """
                SELECT t FROM Ticket t
                JOIN FETCH t.requester
                JOIN FETCH t.category
                JOIN FETCH t.supportTeam
                LEFT JOIN FETCH t.assignee
            """, countQuery = "SELECT COUNT(t) FROM Ticket t")
    Page<Ticket> findCatalogWithFetchJoin(Pageable pageable);

    @Query("""
                SELECT new com.koda.kodadesk.ticket.dtos.TicketSummaryResponse(
                    t.id,
                    t.ticketNumber,
                    t.title,
                    t.ticketType,
                    t.priority,
                    t.status,
                    c.name,
                    st.name,
                    r.fullName,
                    a.fullName,
                    t.version,
                    t.createdAt
                )
                FROM Ticket t
                JOIN t.category c
                JOIN t.supportTeam st
                JOIN t.requester r
                LEFT JOIN t.assignee a
            """)
    Page<TicketSummaryResponse> findCatalogProjection(Pageable pageable);

    @Query("""
            SELECT new com.koda.kodadesk.ticket.dtos.TicketStatusSummaryResponse(
                t.status,
                COUNT(t)
            )
            FROM Ticket t
            LEFT JOIN t.supportTeam st
            LEFT JOIN t.requester r
            LEFT JOIN t.assignee a
            WHERE (
                :isAdmin = true
                OR (:scopeRequesterId IS NOT NULL AND r.id = :scopeRequesterId)
                OR (:scopeAssigneeId IS NOT NULL AND a.id = :scopeAssigneeId)
                OR (:hasTeamScope = true AND st.id IN :scopeTeamIds)
            )
            GROUP BY t.status
            """)
    List<TicketStatusSummaryResponse> summarizeByStatus(
            @Param("isAdmin") boolean isAdmin,
            @Param("scopeRequesterId") Long scopeRequesterId,
            @Param("scopeAssigneeId") Long scopeAssigneeId,
            @Param("hasTeamScope") boolean hasTeamScope,
            @Param("scopeTeamIds") Collection<Long> scopeTeamIds);

}
