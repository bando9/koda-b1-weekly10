package com.koda.kodadesk.supportTeamMember.models;

import java.time.Instant;
import java.util.Objects;

import com.koda.kodadesk.auth.models.User;
import com.koda.kodadesk.supportTeam.models.SupportTeam;
import com.koda.kodadesk.supportTeamMember.enums.TeamMemberRole;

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
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "support_team_members", uniqueConstraints = @UniqueConstraint(name = "uq_support_team_members_team_user", columnNames = {
        "support_team_id", "user_id" }))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SupportTeamMember {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "support_team_id", nullable = false)
    private SupportTeam supportTeam;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "member_role", nullable = false, length = 30)
    private TeamMemberRole memberRole;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name = "joined_at", nullable = false, updatable = false)
    private Instant joinedAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public SupportTeamMember(SupportTeam supportTeam, User user, TeamMemberRole memberRole) {
        this.supportTeam = Objects.requireNonNull(supportTeam, "support team is required");
        this.user = Objects.requireNonNull(user, "user is required");
        this.memberRole = Objects.requireNonNull(memberRole, "member role is required");
        this.isActive = true;
    }

    @PrePersist
    public void onCreate() {
        Instant now = Instant.now();
        this.joinedAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public void changeMemberRole(TeamMemberRole newMemberRole) {
        this.memberRole = Objects.requireNonNull(newMemberRole, "member role is required");
    }

    public void activate() {
        this.isActive = true;
    }

    public void deactivate() {
        this.isActive = false;
    }

    public boolean isAssignable() {
        return this.isActive && this.user.getIsActive() && this.supportTeam.isActive();
    }

}
