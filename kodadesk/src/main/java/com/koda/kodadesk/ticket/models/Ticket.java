package com.koda.kodadesk.ticket.models;

import java.time.Instant;
import java.util.Objects;

import com.koda.kodadesk.auth.models.User;
import com.koda.kodadesk.category.models.Category;
import com.koda.kodadesk.supportTeam.models.SupportTeam;
import com.koda.kodadesk.ticket.enums.TicketPriority;
import com.koda.kodadesk.ticket.enums.TicketStatus;
import com.koda.kodadesk.ticket.enums.TicketType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "tickets")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotBlank
    @Size(max = 30)
    @Column(name = "ticket_number", nullable = false, unique = true, length = 30)
    private String ticketNumber;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requester_id", nullable = false)
    private User requester;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "support_team_id", nullable = false)
    private SupportTeam supportTeam;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id")
    private User assignee;

    @NotBlank
    @Size(max = 200)
    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @NotBlank
    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "ticket_type", nullable = false, length = 30)
    private TicketType ticketType;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 20)
    private TicketPriority priority;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TicketStatus status = TicketStatus.OPEN;

    @Column(name = "pending_reason", columnDefinition = "TEXT")
    private String pendingReason;

    @Column(name = "resolution_summary", columnDefinition = "TEXT")
    private String resolutionSummary;

    @Column(name = "cancellation_reason", columnDefinition = "TEXT")
    private String cancellationReason;

    @Version
    @Column(name = "version", nullable = false)
    private Long version = 0L;

    @Column(name = "assigned_at")
    private Instant assignedAt;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @Column(name = "closed_at")
    private Instant closedAt;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Ticket(
            String ticketNumber,
            User requester,
            Category category,
            String title,
            String description,
            TicketType ticketType,
            TicketPriority priority) {
        if (!category.isActive() || !category.getSupportTeam().isActive()) {
            throw new IllegalStateException("Cannot create ticket with inactive category or support team");
        }
        this.ticketNumber = ticketNumber;
        this.requester = Objects.requireNonNull(requester, "Requester is required");
        this.category = category;
        this.supportTeam = category.getSupportTeam();
        this.title = title;
        this.description = description;
        this.ticketType = ticketType;
        this.priority = priority;
        this.status = TicketStatus.OPEN;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public void assignTo(User agent) {
        if (this.status != TicketStatus.OPEN) {
            throw new IllegalStateException("Ticket can only be assigned when status is OPEN");
        }
        this.assignee = Objects.requireNonNull(agent, "Assignee agent cannot be null");
        this.assignedAt = Instant.now();
    }

    public void startWorking() {
        if (this.status != TicketStatus.OPEN) {
            throw new IllegalStateException("Ticket can only be started from OPEN status");
        }
        if (this.assignee == null) {
            throw new IllegalStateException("Ticket must be assigned to an agent before starting work");
        }
        this.status = TicketStatus.IN_PROGRESS;
        if (this.startedAt == null) {
            this.startedAt = Instant.now();
        }
    }

    public void hold(String reason) {
        if (this.status != TicketStatus.IN_PROGRESS) {
            throw new IllegalStateException("Only IN_PROGRESS tickets can be put on hold");
        }
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Pending reason is required");
        }
        this.status = TicketStatus.PENDING;
        this.pendingReason = reason;
    }

    public void continueWorking() {
        if (this.status != TicketStatus.PENDING) {
            throw new IllegalStateException("Only PENDING tickets can be continued");
        }
        this.status = TicketStatus.IN_PROGRESS;
        this.pendingReason = null;
    }

    public void resolve(String summary) {
        if (this.status != TicketStatus.IN_PROGRESS) {
            throw new IllegalStateException("Only IN_PROGRESS tickets can be resolved");
        }
        if (summary == null || summary.isBlank()) {
            throw new IllegalArgumentException("Resolution summary is required");
        }
        this.status = TicketStatus.RESOLVED;
        this.resolutionSummary = summary;
        this.resolvedAt = Instant.now();
    }

    public void reopen() {
        if (this.status != TicketStatus.RESOLVED) {
            throw new IllegalStateException("Only RESOLVED tickets can be reopened");
        }
        this.status = TicketStatus.IN_PROGRESS;
        this.resolvedAt = null;
    }

    public void confirmResolution() {
        if (this.status != TicketStatus.RESOLVED) {
            throw new IllegalStateException("Only RESOLVED tickets can be confirmed and closed");
        }
        this.status = TicketStatus.CLOSED;
        this.closedAt = Instant.now();
    }

    public void cancel(String reason) {
        if (this.status != TicketStatus.OPEN && this.status != TicketStatus.IN_PROGRESS) {
            throw new IllegalStateException("Ticket cannot be cancelled in status: " + this.status);
        }
        this.status = TicketStatus.CANCELLED;
        this.cancellationReason = reason;
        this.cancelledAt = Instant.now();
    }

    public boolean isOwnedBy(Long userId) {
        return this.requester != null && Objects.equals(this.requester.getId(), userId);
    }

    public boolean isAssignedTo(Long userId) {
        return this.assignee != null && Objects.equals(this.assignee.getId(), userId);
    }

}
