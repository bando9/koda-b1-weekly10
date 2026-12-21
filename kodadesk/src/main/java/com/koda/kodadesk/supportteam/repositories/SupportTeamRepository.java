package com.koda.kodadesk.supportteam.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodadesk.supportteam.models.SupportTeam;

public interface SupportTeamRepository extends JpaRepository<SupportTeam, Long> {
    List<SupportTeam> findByIsActiveTrueOrderByNameAsc();

    List<SupportTeam> findAllByOrderByNameAsc();

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
