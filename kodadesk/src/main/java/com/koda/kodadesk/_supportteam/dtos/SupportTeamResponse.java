package com.koda.kodadesk.supportteam.dtos;

import java.time.Instant;

import com.koda.kodadesk.supportteam.models.SupportTeam;

public record SupportTeamResponse(
        Long id,
        String code,
        String name,
        String description,
        boolean isActive,
        Instant createdAt,
        Instant updatedAt) {

    public static SupportTeamResponse from(SupportTeam supportTeam) {
        return new SupportTeamResponse(
                supportTeam.getId(), supportTeam.getCode(), supportTeam.getName(), supportTeam.getDescription(),
                supportTeam.isActive(), supportTeam.getCreatedAt(), supportTeam.getUpdatedAt());
    }

}
