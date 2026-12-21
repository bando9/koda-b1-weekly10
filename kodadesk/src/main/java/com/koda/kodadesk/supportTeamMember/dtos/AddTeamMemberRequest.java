package com.koda.kodadesk.supportteammember.dtos;

import com.koda.kodadesk.supportteammember.enums.TeamMemberRole;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AddTeamMemberRequest(
                @NotNull @Positive Long supportTeamId,
                @NotNull @Positive Long userId,
                @NotNull TeamMemberRole memberRole) {

}
