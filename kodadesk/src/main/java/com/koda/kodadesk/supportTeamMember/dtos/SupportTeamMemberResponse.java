package com.koda.kodadesk.supportteammember.dtos;

import java.time.Instant;

import com.koda.kodadesk.supportteammember.enums.TeamMemberRole;
import com.koda.kodadesk.supportteammember.models.SupportTeamMember;

public record SupportTeamMemberResponse(
        Long id,
        Long supportTeamId,
        String supportTeamCode,
        String supportTeamName,
        Long userId,
        String username,
        String fullName,
        TeamMemberRole teamMemberRole,
        boolean isActive,
        Instant joinedAt,
        Instant updatedAt) {

    public static SupportTeamMemberResponse from(SupportTeamMember member) {
        return new SupportTeamMemberResponse(
                member.getId(),
                member.getSupportTeam().getId(),
                member.getSupportTeam().getCode(),
                member.getSupportTeam().getName(),
                member.getUser().getId(),
                member.getUser().getUsername(),
                member.getUser().getFullName(),
                member.getMemberRole(),
                member.isActive(),
                member.getJoinedAt(),
                member.getUpdatedAt());
    }
}
