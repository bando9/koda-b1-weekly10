package com.koda.kodadesk.supportteammember.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.koda.kodadesk.supportteammember.enums.TeamMemberRole;
import com.koda.kodadesk.supportteammember.models.SupportTeamMember;

public interface SupportTeamMemberRepository extends JpaRepository<SupportTeamMember, Long> {
        @EntityGraph(attributePaths = { "supportTeam", "user" })
        List<SupportTeamMember> findBySupportTeamIdAndIsActiveTrue(Long supportTeamId);

        @EntityGraph(attributePaths = { "supportTeam", "user" })
        List<SupportTeamMember> findBySupportTeamId(Long supportTeamId);

        @EntityGraph(attributePaths = { "supportTeam", "user" })
        Optional<SupportTeamMember> findWithDetailsById(long id);

        boolean existsBySupportTeamIdAndUserId(Long teamId, Long userId);

        @Query("""
                        SELECT m.supportTeam.id
                        FROM SupportTeamMember m
                        WHERE m.user.id = :userId
                          AND m.memberRole = :role
                          AND m.isActive = true
                        """)
        List<Long> findActiveTeamIdsByUserIdAndRole(
                        @Param("userId") Long userId,
                        @Param("role") TeamMemberRole role);

        // ==========

        Optional<SupportTeamMember> findBySupportTeamIdAndUserIdAndIsActiveTrue(Long supportTeamId, Long userId);

        boolean existsBySupportTeamIdAndUserIdAndMemberRoleAndIsActiveTrue(
                        Long supportTeamId,
                        Long userId,
                        TeamMemberRole memberRole);

        @Query("""
                            SELECT stm.supportTeam.id
                            FROM SupportTeamMember stm
                            WHERE stm.user.id = :userId
                              AND stm.memberRole = 'SUPERVISOR'
                              AND stm.isActive = true
                              AND stm.supportTeam.isActive = true
                        """)
        List<Long> findManagedTeamIdsBySupervisorId(@Param("userId") Long userId);
}
