package com.koda.kodadesk.auth.models;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.koda.kodadesk.auth.enums.RoleCode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "users")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotBlank(message = "username is required")
    @Size(max = 50, message = "maximal 50 characters")
    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    @NotBlank(message = "employee number is required")
    @Size(max = 30, message = "maximal 120 characters")
    @Column(name = "employee_number", nullable = false, unique = true, length = 30)
    private String employeeNumber;

    @NotBlank(message = "full name is required")
    @Size(max = 120, message = "maximal 120 characters")
    @Column(name = "full_name", nullable = false, unique = true, length = 120)
    private String fullName;

    @NotBlank(message = "email is required")
    @Email
    @Size(max = 150)
    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    @Size(max = 25)
    @Column(name = "phone", length = 25)
    private String phone;

    @NotBlank(message = "password is required")
    @Size(max = 255)
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Getter(AccessLevel.NONE)
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "role_id")

    )
    private Set<Role> roles = new HashSet<>();

    public User(String username, String employeeNumber, String fullName, String email, String phone,
            String passwordHash, boolean isActive, Role initialRole) {
        this.username = username;
        this.employeeNumber = employeeNumber;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.passwordHash = passwordHash;
        this.isActive = true;
        if (initialRole != null) {
            this.roles.add(initialRole);
        }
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

    public List<String> roleCodes() {
        return roles.stream()
                .map(role -> role.getCode().name())
                .sorted()
                .toList();
    }

    public void assignRole(Role role) {
        this.roles.add(Objects.requireNonNull(role, "Role cannot be null"));
    }

    public void revokeRole(Role role) {
        this.roles.remove(role);
    }

    public boolean hasRole(RoleCode code) {
        return this.roles.stream().anyMatch(role -> role.getCode() == code);
    }

    public void updateProfile(String fullName, String email, String phone) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
    }

    public void changePassword(String newPasswordhash) {
        if (newPasswordhash == null || newPasswordhash.isBlank()) {
            throw new IllegalArgumentException("password hash cannot be blank");
        }
        this.passwordHash = newPasswordhash;
    }

    public void activate() {
        this.isActive = true;
    }

    public void deactivate() {
        this.isActive = false;
    }

}
