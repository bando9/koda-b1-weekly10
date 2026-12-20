package com.koda.kodadesk.auth.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodadesk.auth.enums.RoleCode;
import com.koda.kodadesk.auth.models.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByCode(RoleCode code);
}
