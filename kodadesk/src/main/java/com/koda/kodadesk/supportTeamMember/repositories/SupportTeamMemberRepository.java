package com.koda.kodadesk.supportTeamMember.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.koda.kodadesk.supportTeamMember.enums.TeamMemberRole;
import com.koda.kodadesk.supportTeamMember.models.SupportTeamMember;

public interface SupportTeamMemberRepository extends JpaRepository<SupportTeamMember, Long> {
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
