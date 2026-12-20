package com.koda.kodadesk.auth.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodadesk.auth.models.User;

public interface UserRepository extends JpaRepository<User, Long> {
    @EntityGraph(attributePaths = { "roles" })
    Optional<User> findByEmailIgnoreCase(String email);

    @EntityGraph(attributePaths = { "roles" })
    Optional<User> findByUsernameIgnoreCase(String username);

    @EntityGraph(attributePaths = { "roles" })
    Optional<User> findByIdAndIsActiveTrue(Long id);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByEmployeeNumberIgnoreCase(String employeeNumber);
}
