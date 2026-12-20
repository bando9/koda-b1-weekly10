package com.koda.kodadesk.category.models;

import java.time.Instant;
import java.util.Objects;

import com.koda.kodadesk.supportteam.models.SupportTeam;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "categories")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Category {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "id")
        private Long id;

        @NotNull
        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "support_team_id", nullable = false)
        private SupportTeam supportTeam;

        @NotBlank
        @Size(max = 30)
        @Column(name = "code", nullable = false, unique = true, length = 30)
        private String code;

        @NotBlank
        @Size(max = 100)
        @Column(name = "name", nullable = false, length = 100)
        private String name;

        @Column(name = "description", columnDefinition = "TEXT")
        private String description;

        @Column(name = "is_active", nullable = false)
        private boolean isActive = true;

        @Column(name = "created_at", nullable = false, updatable = false)
        private Instant createdAt;

        @Column(name = "updated_at", nullable = false)
        private Instant updatedAt;

        public Category(SupportTeam supportTeam, String code, String name, String description) {
                this.code = code;
                updateDetails(supportTeam, name, description);
                this.isActive = true;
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

        public void updateDetails(SupportTeam supportTeam, String name, String description) {
                this.supportTeam = Objects.requireNonNull(supportTeam, "Support team is required");
                this.name = name;
                this.description = description;
        }

        public void activate() {
                this.isActive = true;
        }

        public void deactivate() {
                this.isActive = false;
        }
}
